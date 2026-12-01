package app.sankakucache.patches.viewer

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.sankakucache.patches.shared.Constants.COMPATIBILITY_SANKAKU
import app.sankakucache.patches.shared.JsInjection
import app.sankakucache.patches.shared.jsInjectionPatch

/*
 * The bar under a post (pictures and videos) is two components in the app's JS:
 * HeaderLeftContainer (vote stars + vote count) and HeaderRightContainer (heart, comments, arrow).
 * The script in js/post-viewer-buttons.js wraps HeaderLeftContainer to add the two buttons and
 * passes a smaller size to the stars there (they are 33x33 dp by default).
 *
 * The buttons call the same code as the app's own:
 * - Download: dispatch(downloadPostAction()), as the Download button in the Share post sheet does.
 * - Add to collection: navigateWithParams(ScenesKey.ADD_TO_COLLECTION_TAB, { postId }), as the
 *   post's dropdown menu does.
 * Both show the app's login prompt when you are signed out.
 */
@Suppress("unused")
val postViewerButtonsPatch = patch(
    name = "Post viewer buttons",
    description = "Makes the vote stars under pictures and videos smaller and adds Download and " +
        "Add to collection buttons next to them, so you don't have to open the Share menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SANKAKU)
    dependsOn(jsInjectionPatch)

    val starSize by intOption(
        key = "starSize",
        default = 24,
        values = mapOf(
            "Small (20 dp)" to 20,
            "Medium (24 dp)" to 24,
            "Large (28 dp)" to 28,
            "Original (33 dp)" to 33,
        ),
        title = "Star size",
        description = "Size of each vote star in the post viewer. The app's default is 33 dp.",
        required = true,
    ) { it != null && it in 12..48 }

    val showDownload by booleanOption(
        key = "showDownload",
        default = true,
        title = "Download button",
        description = "Show a Download button next to the stars.",
        required = true,
    )

    val showCollection by booleanOption(
        key = "showCollection",
        default = true,
        title = "Add to collection button",
        description = "Show a button next to the stars that opens Add to collection.",
        required = true,
    )

    execute {
        JsInjection.add(
            JsInjection.script("post-viewer-buttons.js")
                .replace("__STAR_SIZE__", starSize!!.toString())
                .replace("__SHOW_DOWNLOAD__", (showDownload == true).toString())
                .replace("__SHOW_COLLECTION__", (showCollection == true).toString()),
        )
    }
}
