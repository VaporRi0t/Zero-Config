package net.riotzero.zero_config.api.client;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.builder.BooleanToggleBuilder;
import net.riotzero.zero_config.api.client.builder.ColorFieldBuilder;
import net.riotzero.zero_config.api.client.builder.NumberFieldBuilder;
import net.riotzero.zero_config.api.client.builder.SelectorBuilder;
import net.riotzero.zero_config.api.client.builder.SliderBuilder;
import net.riotzero.zero_config.api.client.builder.StringFieldBuilder;
import net.riotzero.zero_config.api.client.builder.SubCategoryBuilder;
import net.riotzero.zero_config.api.client.builder.TextDescriptionBuilder;

import java.util.List;

/** Starts builders for every kind of config row. */
public final class ConfigEntryBuilder {
	private ConfigEntryBuilder() {
	}

	public static ConfigEntryBuilder create() {
		return new ConfigEntryBuilder();
	}

	public BooleanToggleBuilder startBooleanToggle(Component name, boolean value) {
		return new BooleanToggleBuilder(name, value);
	}

	public StringFieldBuilder startStrField(Component name, String value) {
		return new StringFieldBuilder(name, value);
	}

	public NumberFieldBuilder<Integer> startIntField(Component name, int value) {
		return new NumberFieldBuilder<>(name, value, Integer::parseInt);
	}

	public NumberFieldBuilder<Long> startLongField(Component name, long value) {
		return new NumberFieldBuilder<>(name, value, Long::parseLong);
	}

	public NumberFieldBuilder<Float> startFloatField(Component name, float value) {
		return new NumberFieldBuilder<>(name, value, Float::parseFloat);
	}

	public NumberFieldBuilder<Double> startDoubleField(Component name, double value) {
		return new NumberFieldBuilder<>(name, value, Double::parseDouble);
	}

	public SliderBuilder<Integer> startIntSlider(Component name, int value, int min, int max) {
		return new SliderBuilder<>(name, value, min, max, d -> (int) Math.round(d));
	}

	public SliderBuilder<Long> startLongSlider(Component name, long value, long min, long max) {
		return new SliderBuilder<>(name, value, min, max, Math::round);
	}

	/** A slider for decimals, rounded to two decimal places. */
	public SliderBuilder<Float> startFloatSlider(Component name, float value, float min, float max) {
		return new SliderBuilder<Float>(name, value, min, max, d -> Math.round(d * 100) / 100f)
				.setTextGetter(v -> Component.literal(String.format("%.2f", v)));
	}

	/** A slider for decimals, rounded to two decimal places. */
	public SliderBuilder<Double> startDoubleSlider(Component name, double value, double min, double max) {
		return new SliderBuilder<Double>(name, value, min, max, d -> Math.round(d * 100) / 100d)
				.setTextGetter(v -> Component.literal(String.format("%.2f", v)));
	}

	public <E extends Enum<E>> SelectorBuilder<E> startEnumSelector(Component name, Class<E> type, E value) {
		return new SelectorBuilder<>(name, List.of(type.getEnumConstants()), value);
	}

	public <T> SelectorBuilder<T> startSelector(Component name, List<T> values, T value) {
		return new SelectorBuilder<>(name, values, value);
	}

	/** A hex color field; the value is {@code 0xRRGGBB} (or {@code 0xAARRGGBB} with alpha mode). */
	public ColorFieldBuilder startColorField(Component name, int value) {
		return new ColorFieldBuilder(name, value);
	}

	public TextDescriptionBuilder startTextDescription(Component text) {
		return new TextDescriptionBuilder(text);
	}

	public SubCategoryBuilder startSubCategory(Component name) {
		return new SubCategoryBuilder(name);
	}
}
