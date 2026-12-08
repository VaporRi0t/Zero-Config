package net.riotzero.zero_config.demo;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.ZeroConfig;
import net.riotzero.zero_config.api.ConfigFile;
import net.riotzero.zero_config.api.client.AutoConfigScreen;
import net.riotzero.zero_config.api.client.ConfigBuilder;
import net.riotzero.zero_config.api.client.ConfigCategory;
import net.riotzero.zero_config.api.client.ConfigEntryBuilder;

import java.util.List;
import java.util.Optional;

/** The two demo screens: one generated from {@link DemoConfig}, one built by hand. */
final class DemoScreens {
	private static ConfigFile<DemoConfig> demoFile;

	private static boolean enabled = true;
	private static int count = 5;
	private static double scale = 1.0;
	private static String name = "Steve";
	private static DemoConfig.Mode mode = DemoConfig.Mode.FAST;
	private static String fruit = "Apple";
	private static int color = 0xFF8800;

	private DemoScreens() {
	}

	static Screen chooser(Screen parent) {
		Minecraft mc = Minecraft.getInstance();
		return new ConfirmScreen(annotation -> mc.setScreenAndShow(annotation ? annotationDemo(parent) : builderDemo(parent)),
				Component.literal("Zero Config demo"),
				Component.literal("Open the screen generated from DemoConfig's annotations, or the one built by hand with ConfigBuilder?"),
				Component.literal("Annotations"), Component.literal("Builder"));
	}

	static Screen annotationDemo(Screen parent) {
		if (demoFile == null) {
			demoFile = ConfigFile.create("zero_config_demo", DemoConfig.class);
		}
		return AutoConfigScreen.create(demoFile, parent);
	}

	static Screen builderDemo(Screen parent) {
		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.literal("Builder Demo"))
				.setSavingRunnable(() -> ZeroConfig.LOGGER.info(
						"Builder demo saved: enabled={} count={} scale={} name={} mode={} fruit={} color={}",
						enabled, count, scale, name, mode, fruit, Integer.toHexString(color)));
		ConfigEntryBuilder entries = builder.entryBuilder();

		ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
		general.addEntry(entries.startTextDescription(Component.literal("Every widget type ConfigEntryBuilder offers. ")
				.append(Component.literal("Hover a label for its tooltip.").withStyle(ChatFormatting.GRAY))).build());
		general.addEntry(entries.startBooleanToggle(Component.literal("Enabled"), enabled)
				.setDefaultValue(true)
				.setTooltip(Component.literal("A boolean toggle"))
				.setSaveConsumer(v -> enabled = v)
				.build());
		general.addEntry(entries.startIntField(Component.literal("Count"), count)
				.setDefaultValue(5).setMin(0).setMax(10)
				.setTooltip(Component.literal("An int field limited to 0-10"))
				.setSaveConsumer(v -> count = v)
				.build());
		general.addEntry(entries.startDoubleSlider(Component.literal("Scale"), scale, 0.1, 3.0)
				.setDefaultValue(1.0)
				.setTextGetter(v -> Component.literal(String.format("Scale: %.2fx", v)))
				.setSaveConsumer(v -> scale = v)
				.build());
		general.addEntry(entries.startStrField(Component.literal("Name"), name)
				.setDefaultValue("Steve")
				.setErrorSupplier(v -> v.isBlank() ? Optional.of(Component.literal("Name cannot be empty")) : Optional.empty())
				.setSaveConsumer(v -> name = v)
				.build());

		ConfigCategory more = builder.getOrCreateCategory(Component.literal("More"));
		more.addEntry(entries.startEnumSelector(Component.literal("Mode"), DemoConfig.Mode.class, mode)
				.setDefaultValue(DemoConfig.Mode.FAST)
				.setSaveConsumer(v -> mode = v)
				.build());
		more.addEntry(entries.startSelector(Component.literal("Fruit"), List.of("Apple", "Banana", "Cherry"), fruit)
				.setDefaultValue("Apple")
				.setSaveConsumer(v -> fruit = v)
				.build());
		more.addEntry(entries.startColorField(Component.literal("Color"), color)
				.setDefaultValue(0xFF8800)
				.setSaveConsumer(v -> color = v)
				.build());
		more.addEntry(entries.startSubCategory(Component.literal("Restart options"))
				.add(entries.startBooleanToggle(Component.literal("Needs restart"), false)
						.requireRestart()
						.setDefaultValue(false)
						.build())
				.add(entries.startTextDescription(Component.literal("Changing the toggle above shows a restart notice after saving."))
						.setColor(0xFFAAAAAA)
						.build())
				.build());
		return builder.build();
	}
}
