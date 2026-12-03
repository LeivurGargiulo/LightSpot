package dev.leivur.lightspot.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.leivur.lightspot.LightSpotClient;
import dev.leivur.lightspot.LightSpotConfig;
import dev.leivur.lightspot.client.gui.SettingsScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class Keys {
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(LightSpotClient.MOD_ID, "lightspot"));

	private static final KeyMapping CYCLE = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.lightspot.cycle", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, CATEGORY));
	private static final KeyMapping SETTINGS = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.lightspot.settings", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(),
					CATEGORY));

	private Keys() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(Keys::tick);
	}

	private static void tick(Minecraft mc) {
		LightSpotConfig config = LightSpotConfig.get();

		while (CYCLE.consumeClick()) {
			config.cycleMode();
			config.save();

			if (mc.player != null) {
				mc.player.sendOverlayMessage(Component.translatable("lightspot.mode_changed", Component.translatable("lightspot.mode." + config.mode.name().toLowerCase())));
			}
		}

		while (SETTINGS.consumeClick()) {
			SettingsScreen.open();
		}
	}
}
