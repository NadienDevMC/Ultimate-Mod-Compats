package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import nadiendev.umc.UltimateModCompats;

public final class UmcJsonSink {

    private final Map<String, JsonElement> files = new LinkedHashMap<>();

    public void data(String path, JsonElement json) {
        raw("data/" + UltimateModCompats.MODID + "/" + path + ".json", json);
    }

    public void data(String namespace, String path, JsonElement json) {
        raw("data/" + namespace + "/" + path + ".json", json);
    }

    public void assets(String path, JsonElement json) {
        raw("assets/" + UltimateModCompats.MODID + "/" + path + ".json", json);
    }

    /**
     * Two modules may add entries to the same tag (vanilla entity tags, for instance), so a tag written twice gets the
     * values of both. Any other file written twice is a mistake.
     */
    public void raw(String pathFromRoot, JsonElement json) {
        JsonElement existing = files.get(pathFromRoot);
        if (existing == null) {
            files.put(pathFromRoot, json);
            return;
        }
        if (!pathFromRoot.contains("/tags/") || !isTag(existing) || !isTag(json)) {
            throw new IllegalStateException("Duplicate generated file: " + pathFromRoot);
        }
        files.put(pathFromRoot, mergeTags(existing.getAsJsonObject(), json.getAsJsonObject()));
    }

    private static boolean isTag(JsonElement json) {
        return json.isJsonObject() && json.getAsJsonObject().has("values") && json.getAsJsonObject().get("values").isJsonArray();
    }

    private static JsonObject mergeTags(JsonObject first, JsonObject second) {
        JsonObject merged = first.deepCopy();
        boolean replace = first.has("replace") && first.get("replace").getAsBoolean()
                && second.has("replace") && second.get("replace").getAsBoolean();
        merged.addProperty("replace", replace);
        JsonArray values = merged.getAsJsonArray("values");
        for (JsonElement value : second.getAsJsonArray("values")) {
            if (!values.contains(value)) {
                values.add(value.deepCopy());
            }
        }
        return merged;
    }

    Map<String, JsonElement> files() {
        return files;
    }
}
