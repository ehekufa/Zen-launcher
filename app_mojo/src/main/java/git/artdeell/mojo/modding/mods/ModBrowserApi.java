package git.artdeell.mojo.modding.mods;

import androidx.annotation.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import git.artdeell.mojo.modding.modpacks.api.ApiHandler;

import java.util.HashMap;

/** Modrinth requests for single mods (not modpacks). */
public final class ModBrowserApi {
    private static final ApiHandler API = new ApiHandler("https://api.modrinth.com/v2");

    /** A downloadable file of a mod version. */
    public static final class ModFile {
        public final String url;
        public final String filename;
        public final String sha1;

        ModFile(String url, String filename, String sha1) {
            this.url = url;
            this.filename = filename;
            this.sha1 = sha1;
        }
    }

    private ModBrowserApi() {}

    /** Searches mods. Returns the "hits" array, or null if the request failed. */
    @Nullable
    public static JsonArray search(String query, @Nullable String mcVersion, @Nullable String loader) {
        StringBuilder facets = new StringBuilder("[[\"project_type:mod\"]");
        if (mcVersion != null) facets.append(",[\"versions:").append(mcVersion).append("\"]");
        if (loader != null) facets.append(",[\"categories:").append(loader).append("\"]");
        facets.append("]");

        HashMap<String, Object> params = new HashMap<>();
        params.put("facets", facets.toString());
        params.put("query", query == null ? "" : query);
        params.put("limit", 30);
        params.put("index", "relevance");

        JsonObject response = API.get("search", params, JsonObject.class);
        if (response == null) return null;
        return response.getAsJsonArray("hits");
    }

    /** Newest version of a project for the given Minecraft version and loader, or null. */
    @Nullable
    public static JsonObject findVersion(String projectId, @Nullable String mcVersion, @Nullable String loader) {
        HashMap<String, Object> params = new HashMap<>();
        if (mcVersion != null) params.put("game_versions", "[\"" + mcVersion + "\"]");
        if (loader != null) params.put("loaders", "[\"" + loader + "\"]");

        JsonArray versions = API.get("project/" + projectId + "/version", params, JsonArray.class);
        if (versions == null || versions.size() == 0) return null;
        return versions.get(0).getAsJsonObject();
    }

    /** Main file of a version: the one marked primary, otherwise the first one. */
    @Nullable
    public static ModFile primaryFile(JsonObject version) {
        JsonArray files = version.getAsJsonArray("files");
        if (files == null || files.size() == 0) return null;
        JsonObject chosen = files.get(0).getAsJsonObject();
        for (int i = 0; i < files.size(); ++i) {
            JsonObject file = files.get(i).getAsJsonObject();
            if (file.has("primary") && file.get("primary").getAsBoolean()) {
                chosen = file;
                break;
            }
        }
        String sha1 = null;
        if (chosen.has("hashes") && chosen.getAsJsonObject("hashes").has("sha1")) {
            sha1 = chosen.getAsJsonObject("hashes").get("sha1").getAsString();
        }
        return new ModFile(
                chosen.get("url").getAsString(),
                chosen.get("filename").getAsString(),
                sha1
        );
    }
}
