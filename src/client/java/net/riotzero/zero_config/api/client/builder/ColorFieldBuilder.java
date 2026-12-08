package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.ColorEntry;

public class ColorFieldBuilder extends FieldBuilder<Integer, ColorEntry, ColorFieldBuilder> {
	private boolean alpha;

	public ColorFieldBuilder(Component name, int value) {
		super(name, value);
	}

	/** Edits {@code #AARRGGBB} instead of {@code #RRGGBB}. */
	public ColorFieldBuilder setAlphaMode(boolean alpha) {
		this.alpha = alpha;
		return this;
	}

	@Override
	protected ColorEntry createEntry() {
		return new ColorEntry(name, value, alpha);
	}
}
