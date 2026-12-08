package net.riotzero.zero_config.api.client.entry;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.DoubleFunction;
import java.util.function.Function;

/** A slider between a minimum and maximum. */
public class SliderEntry<N extends Number> extends ValueEntry<N> {
	private final double min;
	private final double max;
	private final DoubleFunction<N> fromDouble;
	private final Function<N, Component> textGetter;
	private final Slider slider;

	/**
	 * @param fromDouble turns a raw slider position (already scaled to min..max) into a value, for example by rounding
	 */
	public SliderEntry(Component name, N value, double min, double max, DoubleFunction<N> fromDouble, Function<N, Component> textGetter) {
		super(name, value);
		this.min = min;
		this.max = max;
		this.fromDouble = fromDouble;
		this.textGetter = textGetter;
		this.slider = new Slider(toSlider(value));
	}

	private double toSlider(N v) {
		return max <= min ? 0 : Mth.clamp((v.doubleValue() - min) / (max - min), 0, 1);
	}

	@Override
	protected AbstractWidget getWidget() {
		return slider;
	}

	@Override
	protected void syncWidget() {
		slider.sync();
	}

	private final class Slider extends AbstractSliderButton {
		Slider(double position) {
			super(0, 0, WIDGET_WIDTH, 20, Component.empty(), position);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(textGetter.apply(SliderEntry.this.value));
		}

		@Override
		protected void applyValue() {
			SliderEntry.this.value = fromDouble.apply(min + this.value * (max - min));
		}

		void sync() {
			this.value = toSlider(SliderEntry.this.value);
			updateMessage();
		}
	}
}
