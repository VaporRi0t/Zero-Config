package net.riotzero.zero_config.api.client;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.ConfigListEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One tab of a config screen. */
public class ConfigCategory {
	private final Component name;
	private final List<ConfigListEntry> entries = new ArrayList<>();

	ConfigCategory(Component name) {
		this.name = name;
	}

	public ConfigCategory addEntry(ConfigListEntry entry) {
		entries.add(entry);
		return this;
	}

	public Component getName() {
		return name;
	}

	public List<ConfigListEntry> getEntries() {
		return Collections.unmodifiableList(entries);
	}
}
