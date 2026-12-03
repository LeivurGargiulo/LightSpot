package dev.leivur.lightspot.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.leivur.lightspot.LightSpotConfig;
import dev.leivur.lightspot.client.Scanner;
import dev.leivur.lightspot.model.Planner;
import dev.leivur.lightspot.model.Snapshot;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Draws the result of the last scan: a tint on every tile by how safe it is, and a beam and an
 * outline on each suggested spot. It only reads the finished plan, so the cost of a frame is the
 * number of tiles in the box and nothing else. Vertices are written relative to the camera so far
 * from the origin the float coordinates stay precise.
 */
public final class OverlayRenderer {
	private static final float FLOOR_LIFT = 0.02f;

	private OverlayRenderer() {
	}

	public static void render(LevelRenderContext context) {
		Scanner.State state = Scanner.state();
		Minecraft mc = Minecraft.getInstance();
		PoseStack stack = context.poseStack();

		if (state == null || stack == null || mc.player == null) {
			return;
		}

		LightSpotConfig config = LightSpotConfig.get();
		Vec3 camera = mc.gameRenderer.mainCamera().position();
		Matrix4f matrix = stack.last().pose();
		Snapshot snap = state.snapshot();
		Planner.Result plan = state.plan();

		boolean[] covered = new boolean[snap.size()];

		for (Planner.Spot spot : plan.spots()) {
			for (int i : spot.covered()) {
				covered[i] = true;
			}
		}

		drawTiles(config, snap, covered, camera, matrix);
		drawSpots(config, plan, camera, matrix);
	}

	private static void drawTiles(LightSpotConfig config, Snapshot snap, boolean[] covered, Vec3 camera, Matrix4f matrix) {
		if (!config.showDarkTiles && !config.showSafeTiles) {
			return;
		}

		BufferBuilder buffer = Pipelines.begin(PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
		int dark = LightSpotConfig.parseColor(config.darkColor);
		int night = LightSpotConfig.parseColor(config.nightColor);
		int safe = LightSpotConfig.parseColor(config.safeColor);
		int fixed = LightSpotConfig.parseColor(config.coveredColor);
		boolean any = false;

		for (int i = 0; i < snap.size(); i++) {
			if (!snap.isTile(i)) {
				continue;
			}

			int color;
			float alpha = config.tileOpacity;

			if (snap.blockLight(i) > 0) {
				if (!config.showSafeTiles) {
					continue;
				}

				color = safe;
				alpha *= 0.5f;
			} else if (covered[i]) {
				color = fixed;
				alpha *= 0.8f;
			} else if (!config.showDarkTiles) {
				continue;
			} else {
				color = snap.skyLight(i) >= config.daySkyLight ? night : dark;
			}

			float x = (float) (snap.x(i) - camera.x);
			float y = (float) (snap.y(i) - camera.y) + FLOOR_LIFT;
			float z = (float) (snap.z(i) - camera.z);
			Shapes.flat(buffer, matrix, x + 0.05f, y, z + 0.05f, x + 0.95f, z + 0.95f, color, alpha);
			any = true;
		}

		finish(buffer, any, config.seeThrough ? Pipelines.FACES_SEE_THROUGH : Pipelines.FACES);
	}

	private static void drawSpots(LightSpotConfig config, Planner.Result plan, Vec3 camera, Matrix4f matrix) {
		if (!config.showSuggestions || plan.spots().isEmpty()) {
			return;
		}

		int color = LightSpotConfig.parseColor(config.spotColor);
		BufferBuilder beams = Pipelines.begin(PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
		int rank = 0;

		for (Planner.Spot spot : plan.spots()) {
			float x = (float) (spot.x() - camera.x);
			float y = (float) (spot.y() - camera.y);
			float z = (float) (spot.z() - camera.z);
			float alpha = rank++ == 0 ? 0.6f : 0.35f;
			Shapes.column(beams, matrix, x + 0.35f, y, z + 0.35f, x + 0.65f, y + 2.5f, z + 0.65f, color, alpha);
		}

		finish(beams, true, config.seeThrough ? Pipelines.FACES_SEE_THROUGH : Pipelines.FACES);

		Shapes.lineWidth(config.lineWidth);
		BufferBuilder lines = Pipelines.begin(PrimitiveTopology.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH);
		rank = 0;

		for (Planner.Spot spot : plan.spots()) {
			float x = (float) (spot.x() - camera.x);
			float y = (float) (spot.y() - camera.y);
			float z = (float) (spot.z() - camera.z);
			Shapes.blockOutline(lines, matrix, x, y, z, color, rank++ == 0 ? 1.0f : 0.6f);
		}

		finish(lines, true, config.seeThrough ? Pipelines.LINES_SEE_THROUGH : Pipelines.LINES);
	}

	private static void finish(BufferBuilder buffer, boolean any, RenderPipeline pipeline) {
		MeshData mesh = buffer.build();

		if (mesh == null) {
			return;
		}

		if (any) {
			Pipelines.draw(pipeline, mesh);
		} else {
			mesh.close();
		}
	}
}
