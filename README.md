# RendererPlugin V2

A **renderer plugin** template for Android Minecraft: Java Edition launchers.

This template provides a Kotlin DSL that serializes renderer configuration into JSON at build time and writes it to an application string resource.

The launcher identifies the plugin and loads its renderer libraries by reading the `meta-data` entries in `AndroidManifest.xml`.

## Using the Template

Add the plugin metadata to [AndroidManifest.xml](./app/src/main/AndroidManifest.xml):

```xml
<!-- Reference the new renderer configuration format -->
<meta-data
    android:name="fclPlugin_V2"
    android:resource="@string/config" />

<!-- Optional: maintain compatibility with the legacy plugin architecture -->
<!-- If the plugin supports the new architecture, the launcher will not load the legacy configuration as well. -->
<meta-data
    android:name="fclPlugin"
    android:value="true" />
```

Enable `resValues`; otherwise, the configuration string cannot be generated correctly:

```kotlin
android {
    buildFeatures {
        resValues = true
    }
}
```

### Adding Renderer Libraries

Place the compiled `.so` files in the corresponding ABI directories under `app/src/main/jniLibs/`:

```text
app/src/main/jniLibs/
├── arm64-v8a/
│   └── libxxx.so
├── armeabi-v7a/
│   └── libxxx.so
├── x86/
│   └── libxxx.so
└── x86_64/
    └── libxxx.so
```

## DSL API Reference

### `renderer(...)`

| Parameter | Type | Description |
|---|---|---|
| `displayName` | `String` | The renderer name displayed in the launcher. |
| `rendererId` | `String` | Renderer ID. The launcher assigns this value to the `POJAV_RENDERER` environment variable. |
| `rendererGLPath` | `String` | Path to the renderer library, constructed using `nativePath()`. |
| `rendererEGLPath` | `String` | Path to the renderer EGL library, constructed using `nativePath()`. |
| `dlopenLibPaths` | `List<String>` | A list of library paths that need to be loaded with `dlopen`. |
| `env` | `List<Env>` | Environment variable definitions, constructed using `buildEnvs()`. |
| `minMCVer` | `String?` | Minimum supported Minecraft version (e.g. `"1.17"`). Use `null` for no restriction. |
| `maxMCVer` | `String?` | Maximum supported Minecraft version. Use `null` for no restriction. |

### `nativePath(string)`

```kotlin
nativePath("libXXX.so") // Returns "**|libXXX.so"
```

This prepends the `**|` prefix to the library filename. When the launcher detects this prefix, it replaces it with the plugin's actual `nativeLibraryDir` path.

### `buildEnvs {}`

#### `normal(key, value)`

Defines a fixed environment variable that cannot be configured by the user:

```kotlin
normal("LIB_MESA_NAME", nativePath("libMesa.so"))
```

#### `selectable(key, items, check?, title?)`

Defines an environment variable whose value can be selected from predefined options. The launcher provides a configuration interface based on the options supplied by the plugin.

**The value of this environment variable cannot be combined with a `nativeLibraryDir` path.**

```kotlin
selectable(
    key = "GL_VERSION",
    title = RendererConfig.MetaString("title_gl_version"), // Optional: title resource reference
    check = true, // Optional: default state of the enable/disable control (true: enabled by default, false: disabled by default, null: hide the control and always enable the variable)
    items = RendererConfig.EnvItems(
        defaultValue = "4.6",       // Default value; it is automatically treated as an option, so it does not need to be repeated in values
        values = buildList {        // All available options
            add("4.5")
            add("3.3")
        }
    )
)
```

The `title` parameter links to a localized string resource declared in [AndroidManifest.xml](./app/src/main/AndroidManifest.xml). You must add the corresponding metadata entry:

```xml
<meta-data
    android:name="title_gl_version"
    android:resource="@string/title_gl_version" />
```

#### `customizable(key, defaultValue?, title?)`

Defines an environment variable whose value can be edited by the user. The launcher provides a text input for entering a custom value.

If the value is `null` or left empty, the launcher will not use this environment variable.

**The value of this environment variable cannot be combined with a `nativeLibraryDir` path.**

```kotlin
customizable(
    key = "GL_VERSION",
    title = RendererConfig.MetaString("title_gl_version"), // Optional; see above
    defaultValue = "4.6"
)
```

### `toggleable(key, value, toggle, title?)`

Defines an environment variable that can be enabled or disabled. The launcher provides a toggle to control whether the environment variable is used.

```kotlin
toggleable(
    key = "CUSTOM_ENV",
    value = "VALUE",
    toggle = false, // Defaults to true
    title = RendererConfig.MetaString("title_custom_env") // Optional; see above
)
```

## DSL Plugin

If you already have your own project, you only need to add the DSL plugin to use the same configuration DSL.

### settings.gradle.kts

```kotlin
pluginManagement {
    repositories {
        maven("https://jitpack.io")
        // ...
    }
}
```

### build.gradle.kts

```kotlin
buildscript {
    dependencies {
        classpath("com.github.ZalithLauncher.RendererPlugin-v2:dsl:1.0.1")
    }
}

plugins {
    // ...
}
```
