package app.sankakucache.patches.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * react-native-video's BufferConfig.getCacheSize().
 *
 * The class name is obfuscated, but react-native-video keeps the Kotlin
 * getter names, so the method is matched by name and by a sibling getter.
 * The player only builds its disk cache (folder "RNVCache") when this
 * returns a value above 0, and the Sankaku app never sets it.
 */
object BufferConfigGetCacheSizeFingerprint : Fingerprint(
    name = "getCacheSize",
    returnType = "I",
    parameters = listOf(),
    custom = { _, classDef ->
        classDef.methods.any { it.name == "getMinBufferMs" } &&
            classDef.methods.any { it.name == "getMaxBufferMs" }
    },
)

/**
 * Media3 CacheDataSource.open(DataSpec): long.
 *
 * R8 inlined the default CacheKeyFactory into this method, so the cache key is
 * built here as `dataSpec.key ?: dataSpec.uri.toString()`. This matches the
 * Uri.toString() call and the move-result that holds the key.
 */
object CacheDataSourceOpenFingerprint : Fingerprint(
    returnType = "J",
    parameters = listOf("L"),
    custom = { _, classDef ->
        classDef.methods.any { it.name == "getCacheKeyFactory" } &&
            classDef.methods.any { it.name == "getCache" }
    },
    filters = listOf(
        methodCall(definingClass = "Landroid/net/Uri;", name = "toString"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
