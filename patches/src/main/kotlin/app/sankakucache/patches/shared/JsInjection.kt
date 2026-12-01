package app.sankakucache.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.sankakucache.patches.shared.Constants.COMPATIBILITY_SANKAKU

/**
 * Lets patches change the app's React Native screens with plain JavaScript.
 *
 * The patches' scripts are written to `assets/sankaku_patches.js`, and a hook at the start of
 * `ReactInstance.loadJSBundle` runs that file right before the app's own bundle. The script
 * (`js/prelude.js`) wraps Metro's module `define`, so each JS patch can find a module by its
 * exports, or a component by its function name, and replace it before the rest of the app
 * imports it. Because it hooks the loader, it also works with bundles from OTA updates.
 *
 * To add a JS patch: put a script in `src/main/resources/app/sankakucache/js/`, call
 * `JsInjection.add(JsInjection.script("name.js"))` in the patch's execute block, and add
 * `dependsOn(jsInjectionPatch)`.
 */
object JsInjection {
    private const val ASSET_PATH = "assets/sankaku_patches.js"
    private val scripts = mutableListOf<String>()

    fun add(script: String) {
        scripts += script
    }

    /** Read a script from this project's resources (app/sankakucache/js/<name>). */
    fun script(name: String): String =
        JsInjection::class.java.getResourceAsStream("/app/sankakucache/js/$name")
            ?.use { it.readBytes().toString(Charsets.UTF_8) }
            ?: error("Missing JS patch resource: $name")

    internal fun reset() = scripts.clear()

    internal fun write() {
        if (scripts.isEmpty()) return
        val text = buildString {
            append(script("prelude.js"))
            scripts.forEach { append("\n;\n").append(it) }
            append('\n')
        }
        resourceFile(ASSET_PATH, copy = false).apply {
            parentFile?.mkdirs()
            writeText(text)
        }
    }
}

/** React Native's ReactInstance.loadJSBundle(JSBundleLoader); React Native keeps these names. */
internal object ReactInstanceLoadJsBundleFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/runtime/ReactInstance;",
    name = "loadJSBundle",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/JSBundleLoader;"),
)

val jsInjectionPatch = patch(
    description = "Runs the selected JavaScript patches before the app's own code.",
) {
    compatibleWith(COMPATIBILITY_SANKAKU)

    extendWith("extensions/extension.mpe")

    execute {
        // Patching can run more than once in the same process (e.g. Morphe Manager).
        JsInjection.reset()

        ReactInstanceLoadJsBundleFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, Lapp/sankakucache/extension/JsInjector;->beforeBundle(Ljava/lang/Object;)V",
        )
    }

    // Runs after the dependent patches' execute blocks, once all scripts were added.
    finalize {
        JsInjection.write()
    }
}
