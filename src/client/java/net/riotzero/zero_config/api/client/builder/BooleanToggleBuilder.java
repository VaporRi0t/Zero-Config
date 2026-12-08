package net.riotzero.zero_config.api.client.builder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.BooleanEntry;

import java.util.function.Function;

public class BooleanToggleBuilder extends FieldBuilder<Boolean, BooleanEntry, BooleanToggleBuilder> {
	private Function<Boolean, Component> textGetter = v -> v
			? Component.translatable("zero_config.value.yes").withStyle(ChatFormatting.GREEN)
			: Component.translatable("zero_config.value.no").withStyle(ChatFormatting.RED);

	public BooleanToggleBuilder(Component name, boolean value) {
		super(name, value);
	}

	/** Changes the text shown for true/false (defaults to a green "Yes" and red "No"). */
	public BooleanToggleBuilder setYesNoTextSupplier(Function<Boolean, Component> textGetter) {
		this.textGetter = textGetter;
		return this;
	}

	@Override
	protected BooleanEntry createEntry() {
		return new BooleanEntry(name, value, textGetter);
	}
}
