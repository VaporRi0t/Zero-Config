package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.TextFieldEntry;

import java.util.function.Function;

public class StringFieldBuilder extends FieldBuilder<String, TextFieldEntry<String>, StringFieldBuilder> {
	public StringFieldBuilder(Component name, String value) {
		super(name, value == null ? "" : value);
	}

	@Override
	protected TextFieldEntry<String> createEntry() {
		return new TextFieldEntry<>(name, value, Function.identity(), Function.identity());
	}
}
