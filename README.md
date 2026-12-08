# Zero Config

A config screen API for Fabric (Minecraft 26.3), modeled on [Cloth Config](https://github.com/shedaniel/cloth-config).
It gives you two ways to build a config screen:

- **Annotations**: write a plain class, and the screen is generated from its fields (like Cloth's AutoConfig).
- **Builder**: build the screen by hand with `ConfigBuilder` / `ConfigEntryBuilder` (like Cloth's builder API).

Screens have tabs per category, a search box, reset buttons, tooltips, validation that blocks saving,
collapsible sub-categories, a "discard changes?" prompt and a restart notice for options that need it.

## Using it in another mod

Publish it to your local Maven repository:

```powershell
./gradlew publishToMavenLocal
```

Then in the other mod's `build.gradle`:

```groovy
repositories { mavenLocal() }
dependencies { implementation "net.riotzero.zero_config:zero_config:1.0.0" }
```

Add `"zero_config": "*"` to `depends` in that mod's `fabric.mod.json`, and ship Zero Config alongside it
(or bundle it with `include`).

## Annotation config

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

    @Category("advanced") @RequiresRestart
    public boolean experimental = false;

    @Collapsible
    public Network network = new Network();

    public static class Network {
        public int port = 25565;
    }
}
```

```java
// common initializer
public static final ConfigFile<MyConfig> CONFIG = ConfigFile.create("mymod", MyConfig.class);

// anywhere
int max = CONFIG.get().maxCount;

// client: open the screen
Screen screen = AutoConfigScreen.create(CONFIG, parentScreen);
```

The file is saved as `config/mymod.json`. Missing values keep their defaults, broken files are moved to
`mymod.json.broken`, and `@Range` values are clamped on load. `CONFIG.onSave(cfg -> ...)` runs after every save.

Supported field types: `boolean`, `int`, `long`, `float`, `double` (and boxed forms), `String`, enums,
and nested objects with `@Collapsible`. `@Exclude` hides a field from the screen but still saves it.

Text comes from your lang file when the key exists, otherwise from the field name (`maxCount` → "Max Count"):

| Key | Used for |
| --- | --- |
| `config.<id>.title` | Screen title |
| `config.<id>.category.<category>` | Tab name |
| `config.<id>.option.<field>` | Option name (nested: `network.port`) |
| `config.<id>.option.<field>.tooltip` | Tooltip |
| `config.<id>.enum.<enumname>.<constant>` | Enum value (lower case) |

## Builder

```java
ConfigBuilder builder = ConfigBuilder.create()
        .setParentScreen(parent)
        .setTitle(Component.literal("My Mod"))
        .setSavingRunnable(MyMod::saveConfig);
ConfigEntryBuilder entries = builder.entryBuilder();

builder.getOrCreateCategory(Component.literal("General"))
        .addEntry(entries.startBooleanToggle(Component.literal("Enabled"), cfg.enabled)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Turns the feature on or off"))
                .setSaveConsumer(v -> cfg.enabled = v)
                .build())
        .addEntry(entries.startIntSlider(Component.literal("Count"), cfg.count, 0, 10)
                .setDefaultValue(5)
                .setSaveConsumer(v -> cfg.count = v)
                .build());

return builder.build();
```

| Method | Widget |
| --- | --- |
| `startBooleanToggle` | Yes/No button (`setYesNoTextSupplier` to change text) |
| `startStrField` | Text box |
| `startIntField` / `startLongField` / `startFloatField` / `startDoubleField` | Number box with `setMin` / `setMax` |
| `startIntSlider` / `startLongSlider` / `startFloatSlider` / `startDoubleSlider` | Slider (`setTextGetter` for custom text) |
| `startEnumSelector` / `startSelector` | Button that cycles through values (`setNameProvider`) |
| `startColorField` | Hex color box with swatch (`setAlphaMode`) |
| `startTextDescription` | Wrapped read-only text |
| `startSubCategory` | Collapsible group |

Every value builder also has `setDefaultValue` (enables Reset), `setSaveConsumer`, `setErrorSupplier`
(an error blocks saving), `setTooltip` and `requireRestart`.

For a widget type that doesn't exist yet, extend `ValueEntry<T>` (or `ConfigListEntry` for rows without a value)
and add it with `category.addEntry(...)`.

## Mod Menu

Mod Menu isn't a dependency of this library. In a mod that uses it, register the screen as usual:

```java
public class MyModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> AutoConfigScreen.create(MyMod.CONFIG, parent);
    }
}
```

## Demo (development only)

`src/testmod` is a small demo mod that only loads with `runClient`; it is not included in the built jar.
It adds a **Zero Config Demo** button to the title screen, which opens a screen generated from
`DemoConfig`'s annotations and a screen built by hand with `ConfigBuilder` (`DemoScreens`).
