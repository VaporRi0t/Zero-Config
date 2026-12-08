package net.riotzero.zero_config.api.client.entry;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A row holding one value: label on the left, an editing widget and a reset button on the right.
 * Subclasses provide the widget with {@link #getWidget()} and keep it in sync in {@link #syncWidget()}.
 */
public abstract class ValueEntry<T> extends ConfigListEntry {
	public static final int WIDGET_WIDTH = 150;
	public static final int RESET_WIDTH = 40;
	public static final int ERROR_COLOR = 0xFFFF5555;
	public static final int LABEL_COLOR = 0xFFFFFFFF;

	protected final Component name;
	protected final T original;
	protected T value;
	protected Supplier<T> defaultValue;
	protected Consumer<T> saveConsumer = v -> {};
	protected Function<T, Optional<Component>> errorSupplier = v -> Optional.empty();
	protected List<Component> tooltip = List.of();
	protected boolean requiresRestart;
	protected final Button resetButton;

	protected ValueEntry(Component name, T value) {
		this.name = name;
		this.original = value;
		this.value = value;
		this.resetButton = Button.builder(Component.translatable("zero_config.reset"), b -> resetToDefault())
				.size(RESET_WIDTH, 20)
				.tooltip(Tooltip.create(Component.translatable("zero_config.reset.tooltip")))
				.build();
	}

	/** The widget that edits the value. */
	protected abstract AbstractWidget getWidget();

	/** Updates the widget after the value was changed from outside (for example by reset). */
	protected abstract void syncWidget();

	/** Extra width reserved to the right of the widget, drawn by {@link #extractExtra}. */
	protected int getExtraWidth() {
		return 0;
	}

	protected void extractExtra(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
	}

	@Override
	public Component getName() {
		return name;
	}

	public T getValue() {
		return value;
	}

	public void setValue(T value) {
		this.value = value;
		syncWidget();
	}

	public Optional<T> getDefaultValue() {
		return defaultValue == null ? Optional.empty() : Optional.ofNullable(defaultValue.get());
	}

	public void resetToDefault() {
		getDefaultValue().ifPresent(this::setValue);
	}

	public ValueEntry<T> setDefaultValue(Supplier<T> defaultValue) {
		this.defaultValue = defaultValue;
		return this;
	}

	public ValueEntry<T> setSaveConsumer(Consumer<T> saveConsumer) {
		this.saveConsumer = saveConsumer == null ? v -> {} : saveConsumer;
		return this;
	}

	public ValueEntry<T> setErrorSupplier(Function<T, Optional<Component>> errorSupplier) {
		this.errorSupplier = errorSupplier == null ? v -> Optional.empty() : errorSupplier;
		return this;
	}

	public ValueEntry<T> setTooltip(List<Component> tooltip) {
		this.tooltip = List.copyOf(tooltip);
		return this;
	}

	public ValueEntry<T> setRequiresRestart(boolean requiresRestart) {
		this.requiresRestart = requiresRestart;
		return this;
	}

	@Override
	public boolean isEdited() {
		return !Objects.equals(value, original);
	}

	@Override
	public Optional<Component> getError() {
		return errorSupplier.apply(value);
	}

	@Override
	public boolean requiresRestart() {
		return requiresRestart;
	}

	@Override
	public void save() {
		saveConsumer.accept(value);
	}

	@Override
	public List<? extends AbstractWidget> children() {
		return List.of(getWidget(), resetButton);
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
		Font font = Minecraft.getInstance().font;
		int x = getContentX() + indent;
		int y = getContentY();
		int w = getContentWidth() - indent;
		int h = getContentHeight();

		int extra = getExtraWidth();
		int widgetWidth = Math.min(WIDGET_WIDTH, w / 2) - extra;
		int resetX = x + w - RESET_WIDTH;
		int widgetX = resetX - 4 - extra - widgetWidth;
		int widgetY = y + (h - 20) / 2;

		AbstractWidget widget = getWidget();
		widget.setWidth(widgetWidth);
		widget.setPosition(widgetX, widgetY);
		resetButton.setPosition(resetX, widgetY);
		resetButton.active = getDefaultValue().map(d -> !Objects.equals(d, value)).orElse(false);

		Optional<Component> error = getError();
		MutableComponent label = name.copy();
		if (isEdited()) {
			label.withStyle(ChatFormatting.ITALIC);
		}
		int labelWidth = widgetX - x - 6;
		boolean truncated = font.width(label) > labelWidth;
		FormattedText shown = truncated ? font.substrByWidth(label, labelWidth) : label;
		graphics.text(font, Language.getInstance().getVisualOrder(shown), x, y + (h - font.lineHeight) / 2 + 1,
				error.isPresent() ? ERROR_COLOR : LABEL_COLOR);

		widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
		resetButton.extractRenderState(graphics, mouseX, mouseY, partialTick);
		extractExtra(graphics, widgetX + widgetWidth + 2, widgetY, mouseX, mouseY);

		if (mouseX >= x && mouseX < widgetX - 2 && mouseY >= y && mouseY < y + h) {
			List<Component> lines = new ArrayList<>();
			if (truncated) {
				lines.add(name);
			}
			lines.addAll(tooltip);
			error.ifPresent(e -> lines.add(e.copy().withStyle(ChatFormatting.RED)));
			if (requiresRestart) {
				lines.add(Component.translatable("zero_config.requires_restart").withStyle(ChatFormatting.GOLD));
			}
			if (!lines.isEmpty()) {
				graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
			}
		}
	}
}
