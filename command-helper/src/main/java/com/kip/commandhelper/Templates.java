package com.kip.commandhelper;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Loads the built-in templates plus an optional config/commandhelper_templates.json of your own. */
public final class Templates {
    public record Entry(String label, String command, String note) {}
    public record Category(String name, List<Entry> entries) {}

    private static List<Category> cache;

    private Templates() {}

    public static synchronized List<Category> get() {
        if (cache == null) {
            List<Category> all = new ArrayList<>();
            try (InputStream in = Templates.class.getResourceAsStream("/assets/commandhelper/templates.json")) {
                if (in != null) load(new InputStreamReader(in, StandardCharsets.UTF_8), all);
            } catch (Exception e) {
                System.err.println("[commandhelper] could not read built-in templates: " + e);
            }
            Path user = FabricLoader.getInstance().getConfigDir().resolve("commandhelper_templates.json");
            if (Files.exists(user)) {
                try (Reader r = Files.newBufferedReader(user, StandardCharsets.UTF_8)) {
                    load(r, all);
                } catch (Exception e) {
                    System.err.println("[commandhelper] could not read " + user + ": " + e);
                }
            }
            cache = all;
        }
        return cache;
    }

    private static void load(Reader reader, List<Category> out) {
        JsonArray cats = JsonParser.parseReader(reader).getAsJsonArray();
        for (JsonElement ce : cats) {
            JsonObject co = ce.getAsJsonObject();
            List<Entry> entries = new ArrayList<>();
            for (JsonElement ee : co.getAsJsonArray("entries")) {
                JsonObject eo = ee.getAsJsonObject();
                entries.add(new Entry(
                        eo.get("label").getAsString(),
                        eo.get("command").getAsString(),
                        eo.has("note") ? eo.get("note").getAsString() : ""));
            }
            out.add(new Category(co.get("name").getAsString(), entries));
        }
    }
}
