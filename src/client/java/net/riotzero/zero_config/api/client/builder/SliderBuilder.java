package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.SliderEntry;

import java.util.function.DoubleFunction;
import java.util.function.Function;

public class SliderBuilder<N extends Number> extends FieldBuilder<N, SliderEntry<N>, SliderBuilder<N>> {
	private final double min;
	private final double max;
	private final DoubleFunction<N> fromDouble;
	private Function<N, Component> textGetter = v -> Component.literal(String.valueOf(v));

	public SliderBuilder(Component name, N value, double min, double max, DoubleFunction<N> fromDouble) {
		super(name, value);
		this.min = min;
		this.max = max;
		this.fromDouble = fromDouble;
	}

	/** Changes the text drawn on the slider, for example to add units. */
	public SliderBuilder<N> setTextGetter(Function<N, Component> textGetter) {
		this.textGetter = textGetter;
		return this;
	}

	@Override
	protected SliderEntry<N> createEntry() {
		return new SliderEntry<>(name, value, min, max, fromDouble, textGetter);
	}
}
