package net.riotzero.zero_config.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.riotzero.zero_config.ZeroConfig;
import net.riotzero.zero_config.api.annotation.Collapsible;
import net.riotzero.zero_config.api.annotation.Range;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * A config object stored as JSON in {@code config/<id>.json}.
 * <p>
 * The config class needs a public no-argument constructor; its field initializers are the default values.
 * Fields missing from the file keep their defaults, so adding new options is safe.
 *
 * <pre>{@code
 * public static final ConfigFile<MyConfig> CONFIG = ConfigFile.create("mymod", MyConfig.class);
 * int value = CONFIG.get().someOption;
 * }</pre>
 * On the client, {@code AutoConfigScreen.create(CONFIG, parent)} builds a config screen for it.
 */
public final class ConfigFile<T> {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Map<String, ConfigFile<?>> REGISTRY = new ConcurrentHashMap<>();

	private final String id;
	private final Class<T> type;
	private final Path path;
	private final List<Consumer<T>> saveListeners = new CopyOnWriteArrayList<>();
	private T instance;

	private ConfigFile(String id, Class<T> type) {
		this.id = id;
		this.type = type;
		this.path = FabricLoader.getInstance().getConfigDir().resolve(id + ".json");
	}

	/** Creates, registers and loads a config file. Each id can be registered once. */
	public static <T> ConfigFile<T> create(String id, Class<T> type) {
		ConfigFile<T> file = new ConfigFile<>(id, type);
		if (REGISTRY.putIfAbsent(id, file) != null) {
			throw new IllegalStateException("A config with id '" + id + "' is already registered");
		}
		file.load();
		return file;
	}

	/** Looks up a registered config by id. */
	public static Optional<ConfigFile<?>> byId(String id) {
		return Optional.ofNullable(REGISTRY.get(id));
	}

	public String getId() {
		return id;
	}

	public Class<T> getType() {
		return type;
	}

	public Path getPath() {
		return path;
	}

	/** The live config object. Read options from it; changes are written by {@link #save()}. */
	public T get() {
		return instance;
	}

	/** A new instance holding the default values. */
	public T createDefault() {
		try {
			var constructor = type.getDeclaredConstructor();
			constructor.setAccessible(true);
			return constructor.newInstance();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Config class " + type.getName() + " needs a no-argument constructor", e);
		}
	}

	/** (Re)reads the file. A missing file is created with defaults; a broken one is backed up and replaced. */
	public void load() {
		T loaded = null;
		if (Files.exists(path)) {
			try {
				loaded = GSON.fromJson(Files.readString(path), type);
			} catch (IOException | JsonParseException e) {
				ZeroConfig.LOGGER.error("Could not read config {}, using defaults", path, e);
				backupBrokenFile();
			}
		}
		instance = loaded != null ? loaded : createDefault();
		clampRanges(instance);
		save();
	}

	/** Writes the current values to disk and notifies {@link #onSave} listeners. */
	public void save() {
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(instance));
		} catch (IOException e) {
			ZeroConfig.LOGGER.error("Could not save config {}", path, e);
		}
		for (Consumer<T> listener : saveListeners) {
			listener.accept(instance);
		}
	}

	/** Restores every option to its default and saves. */
	public void reset() {
		instance = createDefault();
		save();
	}

	/** Runs after every save, for example to apply new values. */
	public void onSave(Consumer<T> listener) {
		saveListeners.add(listener);
	}

	private void backupBrokenFile() {
		try {
			Files.move(path, path.resolveSibling(id + ".json.broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			ZeroConfig.LOGGER.error("Could not back up broken config {}", path, e);
		}
	}

	/** Every non-static, non-transient field of the class and its superclasses, in declaration order. */
	public static List<Field> configFields(Class<?> type) {
		List<Field> fields = new ArrayList<>();
		if (type.getSuperclass() != null && type.getSuperclass() != Object.class) {
			fields.addAll(configFields(type.getSuperclass()));
		}
		for (Field field : type.getDeclaredFields()) {
			int mods = field.getModifiers();
			if (Modifier.isStatic(mods) || Modifier.isTransient(mods) || Modifier.isFinal(mods) || field.isSynthetic()) {
				continue;
			}
			field.setAccessible(true);
			fields.add(field);
		}
		return fields;
	}

	private static void clampRanges(Object target) {
		if (target == null) {
			return;
		}
		for (Field field : configFields(target.getClass())) {
			try {
				Range range = field.getAnnotation(Range.class);
				Class<?> t = field.getType();
				if (range != null) {
					if (t == int.class || t == Integer.class) {
						Integer v = (Integer) field.get(target);
						if (v != null) field.set(target, (int) Math.clamp(v, range.min(), range.max()));
					} else if (t == long.class || t == Long.class) {
						Long v = (Long) field.get(target);
						if (v != null) field.set(target, (long) Math.clamp(v, range.min(), range.max()));
					} else if (t == float.class || t == Float.class) {
						Float v = (Float) field.get(target);
						if (v != null) field.set(target, (float) Math.clamp(v, range.min(), range.max()));
					} else if (t == double.class || t == Double.class) {
						Double v = (Double) field.get(target);
						if (v != null) field.set(target, Math.clamp(v, range.min(), range.max()));
					}
				} else if (field.isAnnotationPresent(Collapsible.class)) {
					clampRanges(field.get(target));
				}
			} catch (IllegalAccessException e) {
				ZeroConfig.LOGGER.warn("Could not validate config field {}", field, e);
			}
		}
	}
}
