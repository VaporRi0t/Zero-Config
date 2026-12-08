package net.riotzero.zero_config.api.client.entry;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A row in a config screen. Extend {@link ValueEntry} for an option that holds a value,
 * or this class directly for rows such as text or headers.
 */
public abstract class ConfigListEntry extends ContainerObjectSelectionList.Entry<ConfigListEntry> {
	public static final int DEFAULT_HEIGHT = 24;
	public static final int INDENT_STEP = 12;

	protected int indent;

	/** The name shown for this row, also used by the search box. */
	public abstract Component getName();

	@Override
	public abstract List<? extends AbstractWidget> children();

	@Override
	public List<? extends NarratableEntry> narratables() {
		return children();
	}

	/** Row height for the given list row width. */
	public int getItemHeight(int rowWidth) {
		return DEFAULT_HEIGHT;
	}

	public void setIndent(int indent) {
		this.indent = indent;
	}

	/** Whether the value differs from the one the screen opened with. */
	public boolean isEdited() {
		return false;
	}

	/** An error that blocks saving, if any. */
	public Optional<Component> getError() {
		return Optional.empty();
	}

	public boolean requiresRestart() {
		return false;
	}

	/** Hands the current value to the save consumer. */
	public void save() {
	}

	/** Child rows, for sub-categories. */
	public List<ConfigListEntry> getSubEntries() {
		return List.of();
	}

	public boolean matchesSearch(String lowerCaseQuery) {
		return getName().getString().toLowerCase(Locale.ROOT).contains(lowerCaseQuery);
	}
}
