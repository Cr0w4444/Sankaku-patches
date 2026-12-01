package app.sankakucache.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SANKAKU = Compatibility(
        name = "Sankaku",
        packageName = "com.sankakucomplex.channel.black",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF761C,
        targets = listOf(
            // Version the patches were written and checked against.
            AppTarget(version = "4.29"),
            // Other versions should work as long as the app keeps using
            // react-native-video with Media3, but have not been checked.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
