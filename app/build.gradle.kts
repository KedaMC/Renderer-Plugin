import com.launchers_plugin.renderer.buildscript.RendererConfig
import com.launchers_plugin.renderer.buildscript.buildEnvs
import com.launchers_plugin.renderer.buildscript.buildJsonValue
import com.launchers_plugin.renderer.buildscript.legacyManifest
import com.launchers_plugin.renderer.buildscript.nativePath
import com.launchers_plugin.renderer.buildscript.renderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.launchers_plugin.renderer.dsl")
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
    id("kotlinx-serialization")
}

// Libraries are produced by the CI build, preload whatever the plugin ships.
val preload = listOf("libhardware.so", "libdrm.so")
    .filter { file("src/main/jniLibs/arm64-v8a/$it").exists() }

val mesaEnv = mapOf(
    "LIBGL_ES" to "3",
    "MESA_LOADER_DRIVER_OVERRIDE" to "zink",
    "GALLIUM_DRIVER" to "zink",
    "MESA_GL_VERSION_OVERRIDE" to "4.6",
    "MESA_GLSL_VERSION_OVERRIDE" to "460",
    "force_glsl_extensions_warn" to "true",
    "allow_higher_compat_version" to "true",
    "allow_glsl_extension_directive_midshader" to "true",
)

android {
    namespace = "com.launchers_plugin.renderer"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.launchers_plugin.renderer"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "27.0.0-devel"
        ndk { abiFilters += "arm64-v8a" }
    }

    buildFeatures {
        resValues = true
    }

    packagingOptions {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
        }
        configureEach {
            //应用名
            //app name
            resValue("string","app_name","Kopper Zink 27")
            //包名后缀
            //package name Suffix
            applicationIdSuffix = ".zink27"

            resValue("string", "config", buildJsonValue {
                renderer(
                    displayName = "Kopper Zink 27",
                    // The launcher does its Kopper setup for this exact ID
                    rendererId = "opengles3_desktopgl_zink_kopper",
                    // The plugin ships its own GLX shim
                    rendererGLPath = nativePath("libglxshim.so"),
                    rendererEGLPath = nativePath("libEGL_mesa.so"),
                    dlopenLibPaths = preload.map { nativePath(it) },
                    env = buildEnvs {
                        mesaEnv.forEach { (key, value) -> normal(key, value) }
                        normal("LIB_MESA_NAME", nativePath("libglxshim.so"))
                    },
                    minMCVer = null,
                    maxMCVer = null,
                )
            })

            // Legacy plugin architecture
            manifestPlaceholders.putAll(legacyManifest {
                displayName = "Kopper Zink 27"
                rendererName = "opengles3_desktopgl_zink_kopper"
                rendererLib = "libglxshim.so"
                eglLib = "/libEGL_mesa.so"
                minMCVer = ""
                maxMCVer = ""
                boatEnv {
                    mesaEnv.forEach { (key, value) -> put(key, value) }
                    put("POJAV_RENDERER", "opengles3_desktopgl_zink_kopper")
                }
                pojavEnv {
                    mesaEnv.forEach { (key, value) -> put(key, value) }
                    put("POJAV_RENDERER", "opengles3_desktopgl_zink_kopper")
                }
            })
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_1_8)
    }
}

dependencies {
    implementation(libs.androidx.annotation)
}
