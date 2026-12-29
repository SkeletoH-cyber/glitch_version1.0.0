package com.ruslan.glitch.world;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Язык, на котором говорит Глич (команда /glitchlang en|ru). Переводы лежат в data/glitchmod/glitch_ru.json. */
public final class Tr {
    public static volatile boolean russian = false;
    private static Map<String, String> table;

    private Tr() {}

    private static Map<String, String> table() {
        if (table == null) {
            Map<String, String> map = new HashMap<>();
            try (InputStream in = Tr.class.getResourceAsStream("/data/glitchmod/glitch_ru.json");
                 Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject o = JsonParser.parseReader(reader).getAsJsonObject();
                for (var e : o.entrySet()) map.put(e.getKey(), e.getValue().getAsString());
            } catch (Exception e) {
                System.err.println("[glitchmod] no translation: " + e);
            }
            table = map;
        }
        return table;
    }

    /** Перевод фразы; цветовые коды в начале сохраняются. Неизвестная фраза остаётся как есть. */
    public static String t(String s) {
        if (!russian || s == null) return s;
        int i = 0;
        while (i + 1 < s.length() && s.charAt(i) == '§') i += 2;
        String r = table().get(s.substring(i));
        return r == null ? s : s.substring(0, i) + r;
    }
}
