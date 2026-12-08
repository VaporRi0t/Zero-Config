package net.riotzero.zero_config.api.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.riotzero.zero_config.api.client.entry.ConfigListEntry;

import java.util.List;

/** The scrolling list of rows in a {@link ZeroConfigScreen}. */
public class ConfigEntryList extends ContainerObjectSelectionList<ConfigListEntry> {
	public ConfigEntryList(Minecraft minecraft, int width, int height, int y) {
		super(minecraft, width, height, y, ConfigListEntry.DEFAULT_HEIGHT);
	}

	@Override
	public int getRowWidth() {
		return Math.min(this.width - 40, 400);
	}

	public void setEntries(List<ConfigListEntry> entries, boolean resetScroll) {
		double scroll = scrollAmount();
		clearEntries();
		for (ConfigListEntry entry : entries) {
			addEntry(entry, entry.getItemHeight(getRowWidth()));
		}
		setScrollAmount(resetScroll ? 0 : scroll);
	}
}
