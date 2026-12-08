package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.SelectorEntry;

import java.util.List;
import java.util.function.Function;

public class SelectorBuilder<T> extends FieldBuilder<T, SelectorEntry<T>, SelectorBuilder<T>> {
	private final List<T> values;
	private Function<T, Component> nameProvider = v -> Component.literal(String.valueOf(v));

	public SelectorBuilder(Component name, List<T> values, T value) {
		super(name, value);
		this.values = List.copyOf(values);
	}

	/** Changes how each value is displayed. */
	public SelectorBuilder<T> setNameProvider(Function<T, Component> nameProvider) {
		this.nameProvider = nameProvider;
		return this;
	}

	@Override
	protected SelectorEntry<T> createEntry() {
		return new SelectorEntry<>(name, value, values, nameProvider);
	}
}
