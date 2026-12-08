package net.riotzero.zero_config.api.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.riotzero.zero_config.ZeroConfig;
import net.riotzero.zero_config.api.ConfigFile;
import net.riotzero.zero_config.api.annotation.Category;
import net.riotzero.zero_config.api.annotation.Collapsible;
import net.riotzero.zero_config.api.annotation.ColorPicker;
import net.riotzero.zero_config.api.annotation.Exclude;
import net.riotzero.zero_config.api.annotation.Range;
import net.riotzero.zero_config.api.annotation.RequiresRestart;
import net.riotzero.zero_config.api.annotation.Slider;
import net.riotzero.zero_config.api.annotation.Tooltip;
import net.riotzero.zero_config.api.client.builder.FieldBuilder;
import net.riotzero.zero_config.api.client.builder.NumberFieldBuilder;
import net.riotzero.zero_config.api.client.builder.SubCategoryBuilder;
import net.riotzero.zero_config.api.client.entry.ConfigListEntry;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generates a config screen from the fields of a {@link ConfigFile}'s class.
 * <p>
 * Supported field types: {@code boolean}, {@code int}, {@code long}, {@code float}, {@code double}
 * (and their boxed forms), {@code String}, enums, and nested objects marked {@link Collapsible}.
 * <p>
 * Text comes from translation keys when they exist, otherwise from the field name ("maxCount" becomes "Max Count"):
 * <ul>
 *     <li>{@code config.<id>.title} - screen title</li>
 *     <li>{@code config.<id>.category.<category>} - tab name</li>
 *     <li>{@code config.<id>.option.<field path>} - option name (nested: {@code outer.inner})</li>
 *     <li>{@code config.<id>.option.<field path>.tooltip} - tooltip</li>
 *     <li>{@code config.<id>.enum.<EnumName lower case>.<CONSTANT lower case>} - enum value</li>
 * </ul>
 */
public final class AutoConfigScreen {
	private AutoConfigScreen() {
	}

	public static <T> Screen create(ConfigFile<T> file, Screen parent) {
		T config = file.get();
		T defaults = file.createDefault();
		String id = file.getId();
		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(text("config." + id + ".title", prettify(id)))
				.setSavingRunnable(file::save);
		ConfigEntryBuilder entries = builder.entryBuilder();

		for (Field field : ConfigFile.configFields(config.getClass())) {
			if (field.isAnnotationPresent(Exclude.class)) {
				continue;
			}
			ConfigListEntry entry = createEntry(entries, id, field, config, defaults, field.getName());
			if (entry != null) {
				Category category = field.getAnnotation(Category.class);
				String key = category == null ? "general" : category.value();
				builder.getOrCreateCategory(text("config." + id + ".category." + key, prettify(key))).addEntry(entry);
			}
		}
		return builder.build();
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static ConfigListEntry createEntry(ConfigEntryBuilder entries, String id, Field field, Object target, Object defaults, String path) {
		Class<?> type = field.getType();
		Object current = get(field, target);
		Object def = defaults == null ? null : get(field, defaults);
		String key = "config." + id + ".option." + path;
		Component name = text(key, prettify(field.getName()));
		Range range = field.getAnnotation(Range.class);
		boolean slider = range != null && field.isAnnotationPresent(Slider.class);

		FieldBuilder<?, ?, ?> builder;
		if (type == boolean.class || type == Boolean.class) {
			builder = entries.startBooleanToggle(name, Boolean.TRUE.equals(current));
		} else if ((type == int.class || type == Integer.class) && field.isAnnotationPresent(ColorPicker.class)) {
			builder = entries.startColorField(name, orZero(current).intValue())
					.setAlphaMode(field.getAnnotation(ColorPicker.class).alpha());
		} else if (type == int.class || type == Integer.class) {
			int value = orZero(current).intValue();
			builder = slider
					? entries.startIntSlider(name, value, (int) range.min(), (int) range.max())
					: withRange(entries.startIntField(name, value), range, d -> (int) d);
		} else if (type == long.class || type == Long.class) {
			long value = orZero(current).longValue();
			builder = slider
					? entries.startLongSlider(name, value, (long) range.min(), (long) range.max())
					: withRange(entries.startLongField(name, value), range, d -> (long) d);
		} else if (type == float.class || type == Float.class) {
			float value = orZero(current).floatValue();
			builder = slider
					? entries.startFloatSlider(name, value, (float) range.min(), (float) range.max())
					: withRange(entries.startFloatField(name, value), range, d -> (float) d);
		} else if (type == double.class || type == Double.class) {
			double value = orZero(current).doubleValue();
			builder = slider
					? entries.startDoubleSlider(name, value, range.min(), range.max())
					: withRange(entries.startDoubleField(name, value), range, d -> d);
		} else if (type == String.class) {
			builder = entries.startStrField(name, (String) current);
		} else if (type.isEnum()) {
			String enumKey = "config." + id + ".enum." + type.getSimpleName().toLowerCase(Locale.ROOT) + ".";
			builder = entries.startEnumSelector(name, (Class) type, (Enum) current)
					.setNameProvider(e -> text(enumKey + ((Enum<?>) e).name().toLowerCase(Locale.ROOT), prettify(((Enum<?>) e).name())));
		} else if (field.isAnnotationPresent(Collapsible.class)) {
			if (current == null) {
				return null;
			}
			SubCategoryBuilder sub = entries.startSubCategory(name)
					.setExpanded(field.getAnnotation(Collapsible.class).startExpanded());
			for (Field child : ConfigFile.configFields(current.getClass())) {
				if (child.isAnnotationPresent(Exclude.class)) {
					continue;
				}
				ConfigListEntry entry = createEntry(entries, id, child, current, def, path + "." + child.getName());
				if (entry != null) {
					sub.add(entry);
				}
			}
			return sub.build();
		} else {
			ZeroConfig.LOGGER.warn("Config field {} has unsupported type {}; mark nested objects with @Collapsible or the field with @Exclude",
					field, type.getName());
			return null;
		}

		FieldBuilder raw = builder;
		if (def != null) {
			raw.setDefaultValue(def);
		}
		raw.setSaveConsumer(v -> set(field, target, v));
		raw.setTooltip(tooltip(field, key));
		raw.requireRestart(field.isAnnotationPresent(RequiresRestart.class));
		return raw.build();
	}

	private static <N extends Number & Comparable<N>> NumberFieldBuilder<N> withRange(NumberFieldBuilder<N> builder, Range range,
			java.util.function.DoubleFunction<N> convert) {
		if (range != null) {
			if (range.min() != -Double.MAX_VALUE) {
				builder.setMin(convert.apply(range.min()));
			}
			if (range.max() != Double.MAX_VALUE) {
				builder.setMax(convert.apply(range.max()));
			}
		}
		return builder;
	}

	private static List<Component> tooltip(Field field, String key) {
		List<Component> lines = new ArrayList<>();
		Tooltip tooltip = field.getAnnotation(Tooltip.class);
		if (tooltip != null && tooltip.value().length > 0) {
			for (String line : tooltip.value()) {
				lines.add(text(line, line));
			}
		} else if (Language.getInstance().has(key + ".tooltip")) {
			lines.add(Component.translatable(key + ".tooltip"));
		}
		return lines;
	}

	private static Number orZero(Object value) {
		return value instanceof Number n ? n : 0;
	}

	private static Object get(Field field, Object target) {
		try {
			return field.get(target);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Cannot read config field " + field, e);
		}
	}

	private static void set(Field field, Object target, Object value) {
		try {
			field.set(target, value);
		} catch (IllegalAccessException | IllegalArgumentException e) {
			ZeroConfig.LOGGER.error("Cannot write config field {}", field, e);
		}
	}

	/** A translatable component when the key exists, otherwise the literal fallback. */
	public static Component text(String key, String fallback) {
		return Language.getInstance().has(key) ? Component.translatable(key) : Component.literal(fallback);
	}

	/** "maxCount" / "MAX_COUNT" / "max_count" becomes "Max Count". */
	public static String prettify(String name) {
		String spaced = name.replace('_', ' ').replace('-', ' ')
				.replaceAll("([a-z0-9])([A-Z])", "$1 $2");
		if (spaced.equals(spaced.toUpperCase(Locale.ROOT))) {
			spaced = spaced.toLowerCase(Locale.ROOT);
		}
		StringBuilder out = new StringBuilder();
		for (String word : spaced.trim().split("\\s+")) {
			if (word.isEmpty()) {
				continue;
			}
			if (!out.isEmpty()) {
				out.append(' ');
			}
			out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}
		return out.toString();
	}
}
