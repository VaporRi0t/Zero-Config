package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.ConfigListEntry;
import net.riotzero.zero_config.api.client.entry.SubCategoryEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SubCategoryBuilder {
	private final Component name;
	private final List<ConfigListEntry> entries = new ArrayList<>();
	private boolean expanded;

	public SubCategoryBuilder(Component name) {
		this.name = name;
	}

	public SubCategoryBuilder add(ConfigListEntry entry) {
		entries.add(entry);
		return this;
	}

	public SubCategoryBuilder addAll(Collection<? extends ConfigListEntry> entries) {
		this.entries.addAll(entries);
		return this;
	}

	public SubCategoryBuilder setExpanded(boolean expanded) {
		this.expanded = expanded;
		return this;
	}

	public SubCategoryEntry build() {
		return new SubCategoryEntry(name, entries, expanded);
	}
}
