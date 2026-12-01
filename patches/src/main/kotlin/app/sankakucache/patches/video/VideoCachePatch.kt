package app.sankakucache.patches.video

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel
import app.sankakucache.patches.shared.Constants.COMPATIBILITY_SANKAKU
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/sankakucache/extension/VideoCachePatch;"

@Suppress("unused")
val enableVideoCachePatch = patch(
    name = "Enable video cache",
    description = "Turns on the video player's disk cache, so a video you already watched " +
        "plays from storage instead of downloading again. Cached videos stay in the app's " +
        "private cache folder and are cleared with the app's cache.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SANKAKU)

    val cacheSizeMb by intOption(
        key = "cacheSizeMb",
        default = 1024,
        values = mapOf(
            "512 MB" to 512,
            "1 GB" to 1024,
            "2 GB" to 2048,
            "4 GB" to 4096,
        ),
        title = "Cache size (MB)",
        description = "How much storage the video cache can use. The oldest videos are " +
            "removed first when it is full.",
        required = true,
    ) { it != null && it in 64..32768 }

    execute {
        // 1. Make BufferConfig.getCacheSize() return the chosen size when the app did not set one.
        //    Original body: iget v0, p0, <cacheSize>; return v0
        BufferConfigGetCacheSizeFingerprint.method.apply {
            val returnIndex = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN }
            val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA

            addInstructionsWithLabels(
                returnIndex,
                """
                    if-gtz v$register, :keep
                    const v$register, ${cacheSizeMb!!}
                """,
                ExternalLabel("keep", getInstruction(returnIndex)),
            )
        }

        // 2. Build the cache key from the video link without its expiring query string.
        //    Inserted at the branch target after the key is chosen, so it runs whether the key
        //    came from dataSpec.key or from dataSpec.uri.toString().
        CacheDataSourceOpenFingerprint.let {
            val moveResult = it.instructionMatches.last()
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstructionsAtControlFlowLabel(
                moveResult.index + 1,
                """
                    invoke-static { v$register }, $EXTENSION_CLASS->stableCacheKey(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
    }

    extendWith("extensions/extension.mpe")
}
