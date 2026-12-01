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

package app.sankakucache.patches.ads

import app.morphe.patcher.patch.patch
import app.sankakucache.patches.shared.Constants.COMPATIBILITY_SANKAKU
import app.sankakucache.patches.shared.HermesBundle
import app.sankakucache.patches.shared.HermesBundle.Edit
import app.sankakucache.patches.shared.HermesBundle.Variant
import app.sankakucache.patches.shared.HermesBundle.bytes
import app.sankakucache.patches.updates.disableOtaUpdatesPatch

/*
 * The popup is shown by the JS function `showPopupUpsell`, and the app decides when to show it
 * in `checkShowPopupUpsellModal`. Both are Hermes bytecode in the bundle.
 *
 * Byte signatures credit: HellveticaStandard (github.com/HellveticaStandard/HellveticaPatches, GPL-3.0),
 * re-checked against 4.29-rc103: each occurs exactly once, and the early-return jump lands on
 * `LoadConstUndefined r1; Ret r1`.
 *
 * Hermes opcodes used here: 0xB0 JmpTrue, 0x95 LoadConstTrue, 0x96 LoadConstFalse, 0x76 Ret.
 */

// showPopupUpsell: "GetParentEnvironment r3; LoadFromEnvironment r4, r3, 3; JmpTrue +112, r4".
// Testing r3 (the environment object, always truthy) instead of r4 makes the function return early.
private val showPopupFind = bytes(0x34, 0x03, 0x00, 0x3B, 0x04, 0x03, 0x03, 0xB0, 0x70, 0x04)
private val showPopupReplace = bytes(0x34, 0x03, 0x00, 0x3B, 0x04, 0x03, 0x03, 0xB0, 0x70, 0x03)

// checkShowPopupUpsellModal: the "return true" exits become "return false".
private val checkPopupFind = bytes(
    0x96, 0x02, 0x76, 0x02,
    0x95, 0x02, 0x76, 0x02,
    0x95, 0x02, 0x76, 0x02,
    0x95, 0x02, 0x76, 0x02,
    0x95, 0x02, 0x76, 0x02,
    0x95, 0x02, 0x76, 0x02,
    0x96, 0x02, 0x76, 0x02,
)
private val checkPopupReplace = ByteArray(checkPopupFind.size).also {
    for (i in it.indices step 4) bytes(0x96, 0x02, 0x76, 0x02).copyInto(it, i)
}

@Suppress("unused")
val disableUpgradePopupPatch = patch(
    name = "Disable upgrade popup",
    description = "Stops the \"Want unlimited access? Get Sankaku Infinite!\" popup with the " +
        "Upgrade now button from appearing while you browse. Do not select another patch that " +
        "removes the same popup at the same time.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SANKAKU)

    // Without this, the app can download a newer JS bundle and bring the popup back.
    dependsOn(disableOtaUpdatesPatch)

    execute {
        HermesBundle.apply(
            "Disable upgrade popup",
            listOf(
                Variant(
                    "4.26 to 4.29",
                    listOf(
                        Edit("showPopupUpsell returns early", showPopupFind, showPopupReplace),
                        Edit("checkShowPopupUpsellModal returns false", checkPopupFind, checkPopupReplace),
                    ),
                ),
            ),
        )
    }
}
