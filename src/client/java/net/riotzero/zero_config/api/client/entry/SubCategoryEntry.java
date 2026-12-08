package net.riotzero.zero_config.api.client.entry;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

/** A collapsible group of rows. */
public class SubCategoryEntry extends ConfigListEntry {
	private final Component name;
	private final List<ConfigListEntry> entries;
	private final Button button;
	private boolean expanded;
	private Runnable onToggle = () -> {};

	public SubCategoryEntry(Component name, List<ConfigListEntry> entries, boolean expanded) {
		this.name = name;
		this.entries = List.copyOf(entries);
		this.expanded = expanded;
		this.button = Button.builder(label(), b -> toggle()).size(ValueEntry.WIDGET_WIDTH, 20).build();
	}

	public boolean isExpanded() {
		return expanded;
	}

	public void toggle() {
		expanded = !expanded;
		onToggle.run();
	}

	/** Called by the screen so it can rebuild the list when this is expanded or collapsed. */
	public void setOnToggle(Runnable onToggle) {
		this.onToggle = onToggle;
	}

	private boolean hasErrors(List<ConfigListEntry> list) {
		for (ConfigListEntry entry : list) {
			if (entry.getError().isPresent() || hasErrors(entry.getSubEntries())) {
				return true;
			}
		}
		return false;
	}

	private Component label() {
		MutableComponent label = Component.literal(expanded ? "▼ " : "▶ ").append(name);
		return entries == null || !hasErrors(entries) ? label : label.withStyle(ChatFormatting.RED);
	}

	@Override
	public Component getName() {
		return name;
	}

	@Override
	public List<ConfigListEntry> getSubEntries() {
		return entries;
	}

	@Override
	public List<? extends AbstractWidget> children() {
		return List.of(button);
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
		button.setMessage(label());
		button.setWidth(getContentWidth() - indent);
		button.setPosition(getContentX() + indent, getContentY() + (getContentHeight() - 20) / 2);
		button.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
