/*
 * Copyright (C) 2026 Cr0w4444
 *
 * This file is part of Sankaku Patches, licensed under the GNU General Public License v3.0
 * (see the LICENSE file in the repository root).
 *
 * Derived from HellveticaStandard's "Disable Infinite Upgrade Popup" patch
 * (https://github.com/HellveticaStandard/HellveticaPatches, GPL-3.0): the Hermes bytecode
 * signatures and the analysis of which functions to change come from that work.
 * Thank you to HellveticaStandard.
 */

package app.sankakucache.patches.updates

import app.morphe.patcher.patch.patch
import app.sankakucache.patches.shared.Constants.COMPATIBILITY_SANKAKU
import app.sankakucache.patches.shared.HermesBundle
import app.sankakucache.patches.shared.HermesBundle.Edit
import app.sankakucache.patches.shared.HermesBundle.Variant
import app.sankakucache.patches.shared.HermesBundle.bytes

/*
 * The app's hot-updater can download a newer JS bundle at runtime and run it instead of the
 * patched bundle in the APK, which would undo every JS patch. `checkForUpdate` is made to return
 * null right away, which the app treats as "no update".
 *
 * Byte signature credit: HellveticaStandard (github.com/HellveticaStandard/HellveticaPatches, GPL-3.0),
 * re-checked against 4.29-rc103 (occurs exactly once).
 *
 * The function's first 4 bytes become "LoadConstNull r1; Ret r1"; the rest of the original
 * bytes stay in place and are never reached.
 */
private val checkForUpdateFind =
    bytes(0x93, 0x01, 0x89, 0x03, 0x00, 0x34, 0x02, 0x00, 0x3B, 0x02, 0x02, 0x05, 0x44, 0x04)
private val checkForUpdateReplace =
    bytes(0x94, 0x01, 0x76, 0x01, 0x00, 0x34, 0x02, 0x00, 0x3B, 0x02, 0x02, 0x05, 0x44, 0x04)

@Suppress("unused")
val disableOtaUpdatesPatch = patch(
    name = "Disable OTA updates",
    description = "Stops the app from downloading newer app code in the background. Those " +
        "downloads replace the patched code and can undo other patches, such as " +
        "Disable upgrade popup. App updates from the Play Store or website are not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SANKAKU)

    execute {
        HermesBundle.apply(
            "Disable OTA updates",
            listOf(
                Variant(
                    "4.26 to 4.29",
                    listOf(Edit("checkForUpdate returns null", checkForUpdateFind, checkForUpdateReplace)),
                ),
            ),
        )
    }
}
