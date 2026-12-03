package dev.leivur.lightspot.client.gui;

import dev.leivur.lightspot.LightSpotConfig;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The one settings screen, from Mod Menu or from its key. Numbers are text boxes that apply as
 * you type (a half typed value is ignored until it parses), switches are buttons that read
 * their own state.
 */
public final class SettingsScreen extends Screen {
	private static final int COLUMN = 150;
	private static final int ROW = 24;
	private static final int LABEL = 0xFFFFFFFF;
	private static final int DIM = 0xFFAAAAAA;

	private final Screen parent;
	private final LightSpotConfig config = LightSpotConfig.get();

	public SettingsScreen(Screen parent) {
		super(Component.translatable("lightspot.title"));
		this.parent = parent;
	}

	public static void open() {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreenAndShow(new SettingsScreen(mc.gui.screen()));
	}

	@Override
	protected void init() {
		int left = width / 2 - COLUMN - 5;
		int right = width / 2 + 5;
		int y = 36;

		addRenderableWidget(modeButton(left, y));
		addRenderableWidget(toggle(left, y + ROW, "lightspot.settings.suggestions", () -> config.showSuggestions,
				v -> config.showSuggestions = v));
		addRenderableWidget(toggle(left, y + ROW * 2, "lightspot.settings.dark", () -> config.showDarkTiles,
				v -> config.showDarkTiles = v));
		addRenderableWidget(toggle(left, y + ROW * 3, "lightspot.settings.safe", () -> config.showSafeTiles,
				v -> config.showSafeTiles = v));
		addRenderableWidget(toggle(left, y + ROW * 4, "lightspot.settings.hud", () -> config.showHud,
				v -> config.showHud = v));
		addRenderableWidget(toggle(left, y + ROW * 5, "lightspot.settings.see_through", () -> config.seeThrough,
				v -> config.seeThrough = v));

		number(right, y + 14, config.radius, v -> config.radius = v, 4, 32);
		number(right, y + ROW + 28, config.maxSpots, v -> config.maxSpots = v, 1, 8);
		number(right + 80, y + ROW + 28, config.minGain, v -> config.minGain = v, 1, 100);
		number(right, y + ROW * 2 + 42, config.defaultLevel, v -> config.defaultLevel = v, 1, 15);
		number(right, y + ROW * 3 + 56, config.daySkyLight, v -> config.daySkyLight = v, 1, 15);

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
				.bounds(width / 2 - 100, height - 28, 200, 20).build());
	}

	private Button modeButton(int x, int y) {
		return Button.builder(modeText(), b -> {
			config.cycleMode();
			b.setMessage(modeText());
		}).bounds(x, y, COLUMN, 20).build();
	}

	private Component modeText() {
		return Component.translatable("lightspot.settings.mode",
				Component.translatable("lightspot.mode." + config.mode.name().toLowerCase()));
	}

	/** A number box that writes through as soon as what is typed is a valid value in range. */
	private void number(int x, int y, int initial, IntConsumer set, int min, int max) {
		EditBox box = new EditBox(font, x, y, 70, 20, Component.literal("number"));
		box.setMaxLength(4);
		box.setValue(Integer.toString(initial));
		box.setResponder(text -> {
			try {
				int value = Integer.parseInt(text);

				if (value >= min && value <= max) {
					set.accept(value);
				}
			} catch (NumberFormatException ignored) {
				// Half typed, such as "" : wait for the rest.
			}
		});
		addRenderableWidget(box);
	}

	private Button toggle(int x, int y, String key, BooleanSupplier get, Consumer<Boolean> set) {
		return Button.builder(text(key, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			b.setMessage(text(key, get.getAsBoolean()));
		}).bounds(x, y, COLUMN, 20).build();
	}

	private static Component text(String key, boolean on) {
		return Component.translatable(key, Component.translatable(on ? "options.on" : "options.off"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		int right = width / 2 + 5;
		int y = 36;

		graphics.centeredText(font, title, width / 2, 12, LABEL);
		graphics.text(font, Component.translatable("lightspot.settings.radius"), right, y + 2, DIM, false);
		graphics.text(font, Component.translatable("lightspot.settings.spots"), right, y + ROW + 16, DIM, false);
		graphics.text(font, Component.translatable("lightspot.settings.default_level"), right, y + ROW * 2 + 30, DIM, false);
		graphics.text(font, Component.translatable("lightspot.settings.day_sky"), right, y + ROW * 3 + 44, DIM, false);
	}

	@Override
	public void onClose() {
		config.save();
		minecraft.setScreenAndShow(parent);
	}
}
