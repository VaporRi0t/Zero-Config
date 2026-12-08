package net.riotzero.zero_config.api.client.entry;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** A hex color field ({@code #RRGGBB}, or {@code #AARRGGBB} with alpha) with a preview swatch. */
public class ColorEntry extends TextFieldEntry<Integer> {
	private final boolean alpha;

	public ColorEntry(Component name, int value, boolean alpha) {
		super(name, value, text -> parse(text, alpha), v -> format(v, alpha));
		this.alpha = alpha;
	}

	private static Integer parse(String text, boolean alpha) {
		String hex = text.trim();
		if (hex.startsWith("#")) {
			hex = hex.substring(1);
		} else if (hex.toLowerCase(Locale.ROOT).startsWith("0x")) {
			hex = hex.substring(2);
		}
		if (hex.length() != (alpha ? 8 : 6)) {
			throw new IllegalArgumentException("Wrong length");
		}
		return (int) Long.parseLong(hex, 16);
	}

	private static String format(Integer value, boolean alpha) {
		return alpha ? String.format("#%08X", value) : String.format("#%06X", value & 0xFFFFFF);
	}

	@Override
	protected int getExtraWidth() {
		return 22;
	}

	@Override
	protected void extractExtra(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
		int color = alpha ? value : 0xFF000000 | value;
		graphics.fill(x, y, x + 20, y + 20, 0xFFA0A0A0);
		graphics.fill(x + 1, y + 1, x + 19, y + 19, 0xFF000000);
		graphics.fill(x + 2, y + 2, x + 18, y + 18, color);
	}
}
