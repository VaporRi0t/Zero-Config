package net.riotzero.zero_config.api.client.builder;

import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.api.client.entry.ValueEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Shared options for every value entry builder. */
public abstract class FieldBuilder<T, E extends ValueEntry<T>, SELF extends FieldBuilder<T, E, SELF>> {
	protected final Component name;
	protected final T value;
	protected Supplier<T> defaultValue;
	protected Consumer<T> saveConsumer;
	protected Function<T, Optional<Component>> errorSupplier;
	protected final List<Component> tooltip = new ArrayList<>();
	protected boolean requiresRestart;

	protected FieldBuilder(Component name, T value) {
		this.name = name;
		this.value = value;
	}

	@SuppressWarnings("unchecked")
	protected final SELF self() {
		return (SELF) this;
	}

	/** Enables the reset button, which restores this value. */
	public SELF setDefaultValue(T defaultValue) {
		this.defaultValue = defaultValue == null ? null : () -> defaultValue;
		return self();
	}

	public SELF setDefaultValue(Supplier<T> defaultValue) {
		this.defaultValue = defaultValue;
		return self();
	}

	/** Receives the value when the user presses Save. */
	public SELF setSaveConsumer(Consumer<T> saveConsumer) {
		this.saveConsumer = saveConsumer;
		return self();
	}

	/** Returns an error message for invalid values; any error blocks saving. */
	public SELF setErrorSupplier(Function<T, Optional<Component>> errorSupplier) {
		this.errorSupplier = errorSupplier;
		return self();
	}

	public SELF setTooltip(Component... lines) {
		this.tooltip.clear();
		this.tooltip.addAll(List.of(lines));
		return self();
	}

	public SELF setTooltip(List<Component> lines) {
		this.tooltip.clear();
		this.tooltip.addAll(lines);
		return self();
	}

	public SELF requireRestart() {
		return requireRestart(true);
	}

	public SELF requireRestart(boolean requiresRestart) {
		this.requiresRestart = requiresRestart;
		return self();
	}

	protected abstract E createEntry();

	/** Validation added by the builder itself (such as ranges), checked before the user's error supplier. */
	protected Optional<Component> builtInError(T value) {
		return Optional.empty();
	}

	public E build() {
		E entry = createEntry();
		Function<T, Optional<Component>> custom = errorSupplier;
		entry.setDefaultValue(defaultValue);
		entry.setSaveConsumer(saveConsumer);
		entry.setErrorSupplier(v -> {
			Optional<Component> error = builtInError(v);
			return error.isPresent() || custom == null ? error : custom.apply(v);
		});
		entry.setTooltip(tooltip);
		entry.setRequiresRestart(requiresRestart);
		return entry;
	}
}
