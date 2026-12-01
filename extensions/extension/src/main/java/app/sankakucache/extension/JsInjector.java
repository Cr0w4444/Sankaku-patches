package app.sankakucache.extension;

import android.content.res.AssetManager;
import android.util.Log;

import java.io.InputStream;
import java.lang.reflect.Method;

/**
 * Runs the patches' JavaScript (assets/sankaku_patches.js) in the app's JS runtime right before
 * the app's own bundle, so JS patches can hook modules as the bundle defines them.
 *
 * Called at the start of React Native's ReactInstance.loadJSBundle(JSBundleLoader).
 */
@SuppressWarnings("unused")
public final class JsInjector {
    private static final String TAG = "SankakuPatches";
    public static final String ASSET = "sankaku_patches.js";

    private JsInjector() {
    }

    public static void beforeBundle(Object reactInstance) {
        try {
            AssetManager assets = currentAssets();
            if (assets == null) return;

            // Skip quietly if the asset is missing (no JS patch selected).
            try (InputStream ignored = assets.open(ASSET)) {
                // exists
            }

            // private native void loadJSBundleFromAssets(AssetManager, String)
            Method load = reactInstance.getClass().getDeclaredMethod(
                    "loadJSBundleFromAssets", AssetManager.class, String.class);
            load.setAccessible(true);
            load.invoke(reactInstance, assets, "assets://" + ASSET);
        } catch (Throwable t) {
            Log.e(TAG, "Could not load patch script", t);
        }
    }

    private static AssetManager currentAssets() throws Exception {
        Class<?> activityThread = Class.forName("android.app.ActivityThread");
        Object app = activityThread.getMethod("currentApplication").invoke(null);
        if (app == null) return null;
        return ((android.content.Context) app).getAssets();
    }
}
