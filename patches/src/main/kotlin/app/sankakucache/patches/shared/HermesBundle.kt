package app.sankakucache.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile

/**
 * Helpers for patching the app's compiled JavaScript.
 *
 * Sankaku is a React Native app. Most of its screens and logic are Hermes bytecode in
 * `assets/index.android.bundle`, so patches that change app behavior swap a few bytes there.
 * Each edit is a byte signature plus a replacement of the same length, and every signature
 * must appear exactly once in the bundle so the patch never edits the wrong function.
 */
object HermesBundle {
    const val BUNDLE_PATH = "assets/index.android.bundle"

    class Edit(
        val label: String,
        val find: ByteArray,
        val replace: ByteArray,
    ) {
        init {
            require(find.size == replace.size) { "$label: signature and replacement differ in length" }
        }
    }

    /** Signatures for one app build. The first set whose signatures all match is used. */
    class Variant(val appVersion: String, val edits: List<Edit>)

    fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    /**
     * Apply the first [Variant] whose signatures are all found exactly once.
     * Throws with a clear message when the app build is not supported.
     */
    fun apply(patchName: String, variants: List<Variant>) {
        val file = resourceFile(BUNDLE_PATH)
        val data = file.readBytes()

        for (variant in variants) {
            val positions = variant.edits.map { data.indexesOf(it.find) }
            if (positions.any { it.size != 1 }) continue

            variant.edits.forEachIndexed { i, edit -> edit.replace.copyInto(data, positions[i][0]) }
            file.writeBytes(data)
            return
        }

        throw PatchException(
            "$patchName: this app version is not supported yet (checked " +
                variants.joinToString { it.appVersion } + "). " +
                "If another patch that edits the same screen is also selected, turn one of them off.",
        )
    }

    /** All start positions of [pattern], stopping early once a second match is found. */
    private fun ByteArray.indexesOf(pattern: ByteArray): List<Int> {
        val found = ArrayList<Int>(2)
        val first = pattern[0]
        var i = 0
        val last = size - pattern.size
        while (i <= last) {
            if (this[i] == first) {
                var j = 1
                while (j < pattern.size && this[i + j] == pattern[j]) j++
                if (j == pattern.size) {
                    found += i
                    if (found.size > 1) return found
                }
            }
            i++
        }
        return found
    }
}
