package dev.leivur.lightspot;

import dev.leivur.lightspot.client.Hud;
import dev.leivur.lightspot.client.Keys;
import dev.leivur.lightspot.client.Scanner;
import dev.leivur.lightspot.render.OverlayRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LightSpotClient implements ClientModInitializer {
	public static final String MOD_ID = "lightspot";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LightSpotConfig.get();
		Keys.init();
		ClientTickEvents.END_CLIENT_TICK.register(Scanner::tick);
		LevelRenderEvents.END_MAIN.register(OverlayRenderer::render);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "hud"), Hud::render);
	}
}
