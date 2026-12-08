package net.riotzero.zero_config.api.client.entry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Wrapped, read-only text. */
public class TextDescriptionEntry extends ConfigListEntry {
	private final Component text;
	private final int color;

	public TextDescriptionEntry(Component text, int color) {
		this.text = text;
		this.color = color;
	}

	@Override
	public Component getName() {
		return text;
	}

	@Override
	public List<? extends AbstractWidget> children() {
		return List.of();
	}

	@Override
	public int getItemHeight(int rowWidth) {
		Font font = Minecraft.getInstance().font;
		int lines = font.split(text, Math.max(20, rowWidth - indent - 8)).size();
		return Math.max(12, lines * font.lineHeight + 6);
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
		Font font = Minecraft.getInstance().font;
		int x = getContentX() + indent;
		int y = getContentY() + 1;
		List<FormattedCharSequence> lines = font.split(text, Math.max(20, getContentWidth() - indent));
		for (int i = 0; i < lines.size(); i++) {
			graphics.text(font, lines.get(i), x, y + i * font.lineHeight, color);
		}
	}
}
