package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.TextDescriptionEntry;

public class TextDescriptionBuilder {
	private final Component text;
	private int color = 0xFFE0E0E0;

	public TextDescriptionBuilder(Component text) {
		this.text = text;
	}

	/** ARGB text color. */
	public TextDescriptionBuilder setColor(int color) {
		this.color = color;
		return this;
	}

	public TextDescriptionEntry build() {
		return new TextDescriptionEntry(text, color);
	}
}
