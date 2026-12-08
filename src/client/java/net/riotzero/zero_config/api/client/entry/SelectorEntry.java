package net.riotzero.zero_config.api.client.entry;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Function;

/** Cycles through a fixed list of values (used for enums). */
public class SelectorEntry<T> extends ValueEntry<T> {
	private final CycleButton<T> button;

	public SelectorEntry(Component name, T value, List<T> values, Function<T, Component> nameProvider) {
		super(name, value);
		this.button = CycleButton.builder(nameProvider, value)
				.withValues(values)
				.displayOnlyValue()
				.create(0, 0, WIDGET_WIDTH, 20, name, (b, v) -> this.value = v);
	}

	@Override
	protected AbstractWidget getWidget() {
		return button;
	}

	@Override
	protected void syncWidget() {
		button.setValue(value);
	}
}
