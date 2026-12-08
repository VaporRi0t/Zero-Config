package net.riotzero.zero_config.api.client.entry;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Function;

/** A yes/no toggle. */
public class BooleanEntry extends ValueEntry<Boolean> {
	private final CycleButton<Boolean> button;

	public BooleanEntry(Component name, boolean value, Function<Boolean, Component> textGetter) {
		super(name, value);
		this.button = CycleButton.builder(textGetter, value)
				.withValues(List.of(Boolean.TRUE, Boolean.FALSE))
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
