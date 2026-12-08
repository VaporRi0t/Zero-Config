package net.riotzero.zero_config.api.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.ConfigCategory;
import net.riotzero.zero_config.api.client.entry.ConfigListEntry;
import net.riotzero.zero_config.api.client.entry.SubCategoryEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** The screen built by {@link net.riotzero.zero_config.api.client.ConfigBuilder}. */
public class ZeroConfigScreen extends Screen {
	private static final int TAB_ROW_HEIGHT = 24;

	private final Screen parent;
	private final List<ConfigCategory> categories;
	private final Runnable savingRunnable;
	private final List<Button> tabButtons = new ArrayList<>();
	private HeaderAndFooterLayout layout;
	private ConfigEntryList list;
	private Button saveButton;
	private int selectedCategory;
	private String query = "";
	private Optional<Component> shownError = Optional.empty();

	public ZeroConfigScreen(Screen parent, Component title, List<ConfigCategory> categories, Runnable savingRunnable) {
		super(title);
		this.parent = parent;
		this.categories = List.copyOf(categories);
		this.savingRunnable = savingRunnable;
	}

	@Override
	protected void init() {
		boolean tabs = categories.size() > 1;
		layout = new HeaderAndFooterLayout(this, HeaderAndFooterLayout.DEFAULT_HEADER_AND_FOOTER_HEIGHT + (tabs ? TAB_ROW_HEIGHT : 0),
				HeaderAndFooterLayout.DEFAULT_HEADER_AND_FOOTER_HEIGHT);

		LinearLayout header = layout.addToHeader(LinearLayout.vertical().spacing(6));
		header.defaultCellSetting().alignHorizontallyCenter();
		header.addChild(new StringWidget(title, font));
		tabButtons.clear();
		if (tabs) {
			LinearLayout row = header.addChild(LinearLayout.horizontal().spacing(2));
			int available = width - 20;
			int[] widths = new int[categories.size()];
			int total = 0;
			for (int i = 0; i < categories.size(); i++) {
				widths[i] = Math.clamp(font.width(categories.get(i).getName()) + 16, 50, 120);
				total += widths[i] + 2;
			}
			for (int i = 0; i < categories.size(); i++) {
				final int index = i;
				int w = total > available ? Math.max(20, available / categories.size() - 2) : widths[i];
				Button tab = Button.builder(categories.get(i).getName(), b -> selectCategory(index)).width(w).build();
				tab.active = i != selectedCategory;
				tabButtons.add(row.addChild(tab));
			}
		}

		list = layout.addToContents(new ConfigEntryList(minecraft, width, layout.getContentHeight(), layout.getHeaderHeight()));

		LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		Component searchHint = Component.translatable("zero_config.search");
		EditBox search = new EditBox(font, 0, 0, 120, 20, searchHint);
		search.setHint(searchHint.copy().setStyle(EditBox.SEARCH_HINT_STYLE));
		search.setValue(query);
		search.setResponder(text -> {
			query = text;
			refreshList(true);
		});
		footer.addChild(search);
		footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose()).width(100).build());
		saveButton = footer.addChild(Button.builder(Component.translatable("zero_config.save"), b -> saveAndClose()).width(100).build());

		layout.visitWidgets(this::addRenderableWidget);
		for (ConfigListEntry entry : allEntries()) {
			if (entry instanceof SubCategoryEntry sub) {
				sub.setOnToggle(() -> refreshList(false));
			}
		}
		repositionElements();
		refreshList(false);
		shownError = Optional.empty();
		updateErrorState();
	}

	@Override
	protected void repositionElements() {
		layout.arrangeElements();
		if (list != null) {
			list.updateSize(width, layout);
		}
	}

	/** Switches to the category (tab) at the given index. */
	public void selectCategory(int index) {
		selectedCategory = index;
		for (int i = 0; i < tabButtons.size(); i++) {
			tabButtons.get(i).active = i != index;
		}
		refreshList(true);
	}

	/** Rebuilds the visible rows from the selected category, expanded sub-categories and the search text. */
	public void refreshList(boolean resetScroll) {
		String lowerQuery = query.trim().toLowerCase(Locale.ROOT);
		List<ConfigListEntry> visible = new ArrayList<>();
		for (ConfigListEntry entry : categories.get(selectedCategory).getEntries()) {
			collectVisible(entry, 0, lowerQuery, visible);
		}
		list.setEntries(visible, resetScroll);
	}

	/** Adds the entry (and its children when shown) if it matches the search; returns whether anything was added. */
	private boolean collectVisible(ConfigListEntry entry, int depth, String lowerQuery, List<ConfigListEntry> out) {
		entry.setIndent(depth * ConfigListEntry.INDENT_STEP);
		List<ConfigListEntry> children = entry.getSubEntries();
		if (lowerQuery.isEmpty()) {
			out.add(entry);
			if (entry instanceof SubCategoryEntry sub && sub.isExpanded()) {
				for (ConfigListEntry child : children) {
					collectVisible(child, depth + 1, lowerQuery, out);
				}
			}
			return true;
		}
		boolean selfMatches = entry.matchesSearch(lowerQuery);
		List<ConfigListEntry> matchingChildren = new ArrayList<>();
		for (ConfigListEntry child : children) {
			// a matching group name shows its whole group
			collectVisible(child, depth + 1, selfMatches ? "" : lowerQuery, matchingChildren);
		}
		if (selfMatches || !matchingChildren.isEmpty()) {
			out.add(entry);
			out.addAll(matchingChildren);
			return true;
		}
		return false;
	}

	private List<ConfigListEntry> allEntries() {
		List<ConfigListEntry> all = new ArrayList<>();
		for (ConfigCategory category : categories) {
			flatten(category.getEntries(), all);
		}
		return all;
	}

	private static void flatten(List<ConfigListEntry> entries, List<ConfigListEntry> out) {
		for (ConfigListEntry entry : entries) {
			out.add(entry);
			flatten(entry.getSubEntries(), out);
		}
	}

	private static Optional<Component> firstError(List<ConfigListEntry> entries) {
		for (ConfigListEntry entry : entries) {
			Optional<Component> error = entry.getError();
			if (error.isPresent()) {
				return Optional.of(Component.empty().append(entry.getName()).append(": ").append(error.get()));
			}
			Optional<Component> child = firstError(entry.getSubEntries());
			if (child.isPresent()) {
				return child;
			}
		}
		return Optional.empty();
	}

	private boolean isEdited() {
		return allEntries().stream().anyMatch(ConfigListEntry::isEdited);
	}

	@Override
	public void tick() {
		super.tick();
		updateErrorState();
	}

	private void updateErrorState() {
		Optional<Component> error = Optional.empty();
		for (int i = 0; i < categories.size(); i++) {
			Optional<Component> categoryError = firstError(categories.get(i).getEntries());
			if (error.isEmpty()) {
				error = categoryError;
			}
			if (i < tabButtons.size()) {
				Component name = categories.get(i).getName();
				tabButtons.get(i).setMessage(categoryError.isPresent() ? name.copy().withStyle(ChatFormatting.RED) : name);
			}
		}
		saveButton.active = error.isEmpty();
		if (!error.equals(shownError)) {
			shownError = error;
			saveButton.setTooltip(error.map(e -> Tooltip.create(e.copy().withStyle(ChatFormatting.RED))).orElse(null));
		}
	}

	private void saveAndClose() {
		List<ConfigListEntry> entries = allEntries();
		if (firstError(entries).isPresent()) {
			return;
		}
		boolean restart = entries.stream().anyMatch(e -> e.isEdited() && e.requiresRestart());
		entries.forEach(ConfigListEntry::save);
		savingRunnable.run();
		if (restart) {
			minecraft.setScreenAndShow(new AlertScreen(() -> minecraft.setScreenAndShow(parent),
					Component.translatable("zero_config.restart.title"), Component.translatable("zero_config.restart.message")));
		} else {
			minecraft.setScreenAndShow(parent);
		}
	}

	@Override
	public void onClose() {
		if (isEdited()) {
			minecraft.setScreenAndShow(new ConfirmScreen(discard -> minecraft.setScreenAndShow(discard ? parent : this),
					Component.translatable("zero_config.discard.title"), Component.translatable("zero_config.discard.message"),
					Component.translatable("zero_config.discard.yes"), Component.translatable("zero_config.discard.no")));
		} else {
			minecraft.setScreenAndShow(parent);
		}
	}
}
