package net.riotzero.zero_config.api.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.gui.ZeroConfigScreen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Builds a config screen by hand.
 *
 * <pre>{@code
 * ConfigBuilder builder = ConfigBuilder.create()
 *         .setParentScreen(parent)
 *         .setTitle(Component.literal("My Mod"))
 *         .setSavingRunnable(MyMod.CONFIG::save);
 * ConfigEntryBuilder entries = builder.entryBuilder();
 * builder.getOrCreateCategory(Component.literal("General"))
 *         .addEntry(entries.startBooleanToggle(Component.literal("Enabled"), cfg.enabled)
 *                 .setDefaultValue(true)
 *                 .setSaveConsumer(v -> cfg.enabled = v)
 *                 .build());
 * return builder.build();
 * }</pre>
 */
public final class ConfigBuilder {
	private final Map<Component, ConfigCategory> categories = new LinkedHashMap<>();
	private Screen parent;
	private Component title = Component.translatable("zero_config.title.default");
	private Runnable savingRunnable = () -> {};

	private ConfigBuilder() {
	}

	public static ConfigBuilder create() {
		return new ConfigBuilder();
	}

	/** The screen to return to when the config screen closes. */
	public ConfigBuilder setParentScreen(Screen parent) {
		this.parent = parent;
		return this;
	}

	public ConfigBuilder setTitle(Component title) {
		this.title = title;
		return this;
	}

	/** Runs once after all save consumers, typically to write the config file. */
	public ConfigBuilder setSavingRunnable(Runnable savingRunnable) {
		this.savingRunnable = savingRunnable == null ? () -> {} : savingRunnable;
		return this;
	}

	public ConfigCategory getOrCreateCategory(Component name) {
		return categories.computeIfAbsent(name, ConfigCategory::new);
	}

	public ConfigEntryBuilder entryBuilder() {
		return ConfigEntryBuilder.create();
	}

	public Screen build() {
		if (categories.isEmpty()) {
			throw new IllegalStateException("A config screen needs at least one category");
		}
		return new ZeroConfigScreen(parent, title, new ArrayList<>(categories.values()), savingRunnable);
	}
}
