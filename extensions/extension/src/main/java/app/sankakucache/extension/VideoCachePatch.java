package app.sankakucache.extension;

/**
 * Called from the patched Media3 CacheDataSource to build the cache key.
 * The app's video links can carry expiring tokens in the query string,
 * so the same video gets a new link each time. Using the link without its
 * query string as the key lets a replay find the file already on disk.
 */
@SuppressWarnings("unused")
public final class VideoCachePatch {

    private VideoCachePatch() {
    }

    public static String stableCacheKey(String key) {
        try {
            if (key == null) return null;

            // Only touch web links. A custom key set by the app is left alone.
            if (!key.startsWith("https://") && !key.startsWith("http://")) return key;

            int cut = key.length();
            int query = key.indexOf('?');
            if (query >= 0) cut = query;
            int fragment = key.indexOf('#');
            if (fragment >= 0 && fragment < cut) cut = fragment;
            if (cut == key.length()) return key;

            String base = key.substring(0, cut);

            // Only drop the query when the path ends in a file name (for example
            // ".../ab/cd/abcd1234.mp4"). Links such as "/video?id=123" use the
            // query to say which file it is, so they keep their full link.
            int slash = base.lastIndexOf('/');
            String lastSegment = slash >= 0 ? base.substring(slash + 1) : base;
            int dot = lastSegment.lastIndexOf('.');
            if (dot <= 0 || dot == lastSegment.length() - 1) return key;

            // Drop the scheme and host too. The same file can be served from
            // different hosts (for example a mirror or CDN node), and the path
            // alone already identifies the file.
            int hostStart = base.indexOf("://") + 3;
            int pathStart = base.indexOf('/', hostStart);
            if (pathStart > 0) return "video-cache:" + base.substring(pathStart);

            return base;
        } catch (Exception ex) {
            return key;
        }
    }
}
