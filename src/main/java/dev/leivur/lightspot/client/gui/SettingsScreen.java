package dev.leivur.lightspot.client.gui;

import dev.leivur.lightspot.LightSpotConfig;
import dev.leivur.ui.config.ConfigBuilder;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The one settings screen, from Mod Menu or from its key. Built with LeivurUI's ConfigBuilder. */
public final class SettingsScreen {
	private SettingsScreen() {
	}

	public static void open() {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreenAndShow(create(mc.gui.screen()));
	}

	public static Screen create(Screen parent) {
		LightSpotConfig c = LightSpotConfig.get();
		return ConfigBuilder.create(Component.translatable("lightspot.title"))
				.onSave(c::save)
				.choice(Component.translatable("lightspot.settings.mode"), List.of(LightSpotConfig.Mode.values()),
						() -> c.mode, v -> c.mode = v, LightSpotConfig.Mode.HOLDING,
						m -> Component.translatable("lightspot.mode." + m.name().toLowerCase(Locale.ROOT)))
				.toggle(Component.translatable("lightspot.settings.suggestions"), () -> c.showSuggestions,
						v -> c.showSuggestions = v, true)
				.toggle(Component.translatable("lightspot.settings.dark"), () -> c.showDarkTiles,
						v -> c.showDarkTiles = v, true)
				.toggle(Component.translatable("lightspot.settings.grid"), () -> c.showGrid, v -> c.showGrid = v, true)
				.toggle(Component.translatable("lightspot.settings.hud"), () -> c.showHud, v -> c.showHud = v, true)
				.toggle(Component.translatable("lightspot.settings.see_through"), () -> c.seeThrough,
						v -> c.seeThrough = v, false)
				.integer(Component.translatable("lightspot.settings.radius"), () -> c.radius, v -> c.radius = v, 12, 4, 32)
				.integer(Component.translatable("lightspot.settings.grid_radius"), () -> c.gridRadius, v -> c.gridRadius = v, 8, 2, 32)
				.integer(Component.translatable("lightspot.settings.inside"), () -> c.insideDepth,
						v -> c.insideDepth = v, 4, 0, 12)
				.integer(Component.translatable("lightspot.settings.default_level"), () -> c.defaultLevel,
						v -> c.defaultLevel = v, 14, 1, 15)
				.integer(Component.translatable("lightspot.settings.day_sky"), () -> c.daySkyLight,
						v -> c.daySkyLight = v, 8, 1, 15)
				.build(parent);
	}
}
