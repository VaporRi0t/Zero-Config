![Zero Config: validation and error highlighting](https://cdn.modrinth.com/data/cached_images/386d0cba6a86b51d60bc9b9a1d3c45d0156c2aae_0.webp)

# Zero Config

**Zero Config** is a lightweight config library for Fabric mods. It gives your mod a JSON config file and a clean,
vanilla-style in-game config screen, with almost no code.

> This is a library. It does nothing on its own; install it if a mod you use requires it.

## What it does

- **Config files:** saves your settings to `config/<modid>.json`, fills in defaults for missing options, and backs up broken files instead of crashing.
- **Generated screens:** turn a plain Java class into a full config screen with a few annotations.
- **Hand-built screens:** a builder API for full control over every option.
- **Many option types:** Yes/No toggles, text fields, number fields with min/max, sliders, enum and list pickers, hex color fields with a live preview, text descriptions, and collapsible groups.
- **Built-in polish:** tabs for categories, a search box, per-option Reset buttons, tooltips, and a "Discard changes?" prompt when you cancel.
- **Validation:** invalid values turn red and block saving, with a clear error message.
- **Restart notices:** options marked "requires restart" tell the player after saving.

![Color fields, pickers and collapsible groups](https://cdn.modrinth.com/data/cached_images/d17109ddf9f5b105b318cd3a707fe28a6c1d2209_0.webp)

## How to use it (for mod developers)

**1. Write a config class.** Field values are the defaults.

```java
public class MyConfig {
    @Tooltip("Turns the feature on or off.")
    public boolean enabled = true;

    @Range(min = 1, max = 64)
    public int maxCount = 16;

    @Slider @Range(min = 0, max = 1)
    public double volume = 0.75;

    @Category("visuals") @ColorPicker
    public int color = 0x55FFAA;

    @Category("advanced") @Collapsible
    public Network network = new Network();

    public static class Network {
        public int port = 25565;
    }
}
```

**2. Register it** in your mod initializer.

```java
public static final ConfigFile<MyConfig> CONFIG = ConfigFile.create("mymod", MyConfig.class);
```

**3. Read your settings** anywhere.

```java
if (MyMod.CONFIG.get().enabled) { ... }
```

**4. Open the screen** (client side), for example from Mod Menu:

```java
public class MyModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> AutoConfigScreen.create(MyMod.CONFIG, parent);
    }
}
```

That's it: tabs, sliders, color pickers and nested groups are all generated from your class.

![A screen generated from annotations, with a nested group](https://cdn.modrinth.com/data/cached_images/58d8e0fa840c647e06fd11d027ae88bf0614fa2c_0.webp)

### Prefer full control? Use the builder

```java
ConfigBuilder builder = ConfigBuilder.create()
        .setParentScreen(parent)
        .setTitle(Component.literal("My Mod"))
        .setSavingRunnable(MyMod::saveConfig);
ConfigEntryBuilder entries = builder.entryBuilder();

builder.getOrCreateCategory(Component.literal("General"))
        .addEntry(entries.startIntSlider(Component.literal("Count"), count, 0, 10)
                .setDefaultValue(5)
                .setTooltip(Component.literal("How many to spawn"))
                .setSaveConsumer(v -> count = v)
                .build());

return builder.build();
```

### Adding it to your project

```groovy
repositories {
    maven { url "https://api.modrinth.com/maven" }
}

dependencies {
    implementation "maven.modrinth:PROJECT_SLUG:1.0.0"
}
```

Then add `"zero_config": "*"` to `depends` in your `fabric.mod.json`.

![Color picker and slider tab](https://cdn.modrinth.com/data/cached_images/b38c710c6cd84d53414e512a13239d3856012f04_0.webp)

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1+
- Fabric API
- Java 25+
- Mod Menu is optional (recommended, so players can open config screens)
