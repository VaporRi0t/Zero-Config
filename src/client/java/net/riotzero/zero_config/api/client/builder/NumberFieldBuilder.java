package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.TextFieldEntry;

import java.util.Optional;
import java.util.function.Function;

/** A text field for a number, with optional minimum and maximum. */
public class NumberFieldBuilder<N extends Number & Comparable<N>> extends FieldBuilder<N, TextFieldEntry<N>, NumberFieldBuilder<N>> {
	private final Function<String, N> parser;
	private N min;
	private N max;

	public NumberFieldBuilder(Component name, N value, Function<String, N> parser) {
		super(name, value);
		this.parser = parser;
	}

	public NumberFieldBuilder<N> setMin(N min) {
		this.min = min;
		return this;
	}

	public NumberFieldBuilder<N> setMax(N max) {
		this.max = max;
		return this;
	}

	@Override
	protected Optional<Component> builtInError(N value) {
		if (min != null && value.compareTo(min) < 0) {
			return Optional.of(Component.translatable("zero_config.error.too_small", min));
		}
		if (max != null && value.compareTo(max) > 0) {
			return Optional.of(Component.translatable("zero_config.error.too_large", max));
		}
		return Optional.empty();
	}

	@Override
	protected TextFieldEntry<N> createEntry() {
		return new TextFieldEntry<>(name, value, s -> parser.apply(s.trim()), String::valueOf);
	}
}
