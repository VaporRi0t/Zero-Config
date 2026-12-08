package net.riotzero.zero_config.api.client.entry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.Optional;
import java.util.function.Function;

/**
 * A text box whose text is parsed into the value. Text that does not parse shows an error and blocks saving.
 */
public class TextFieldEntry<T> extends ValueEntry<T> {
	protected final EditBox box;
	private final Function<String, T> parser;
	private final Function<T, String> formatter;
	private Component parseError;
	private boolean syncing;

	public TextFieldEntry(Component name, T value, Function<String, T> parser, Function<T, String> formatter) {
		super(name, value);
		this.parser = parser;
		this.formatter = formatter;
		this.box = new EditBox(Minecraft.getInstance().font, 0, 0, WIDGET_WIDTH, 20, name);
		this.box.setMaxLength(32767);
		this.box.setValue(formatter.apply(value));
		this.box.moveCursorToStart(false);
		this.box.setResponder(this::onTextChanged);
	}

	private void onTextChanged(String text) {
		if (syncing) {
			return;
		}
		try {
			T parsed = parser.apply(text);
			if (parsed == null) {
				throw new IllegalArgumentException();
			}
			this.value = parsed;
			this.parseError = null;
		} catch (RuntimeException e) {
			this.parseError = Component.translatable("zero_config.error.invalid_value", text);
		}
	}

	@Override
	protected AbstractWidget getWidget() {
		return box;
	}

	@Override
	protected void syncWidget() {
		syncing = true;
		box.setValue(formatter.apply(value));
		box.moveCursorToStart(false);
		syncing = false;
		parseError = null;
	}

	@Override
	public boolean isEdited() {
		return parseError != null || super.isEdited();
	}

	@Override
	public Optional<Component> getError() {
		return parseError != null ? Optional.of(parseError) : super.getError();
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
		box.setTextColor(getError().isPresent() ? ERROR_COLOR : EditBox.DEFAULT_TEXT_COLOR);
		super.extractContent(graphics, mouseX, mouseY, hovered, partialTick);
	}
}
