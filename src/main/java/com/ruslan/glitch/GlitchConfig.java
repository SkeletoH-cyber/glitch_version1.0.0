package com.ruslan.glitch;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Настройки мода (файл config/glitchmod.properties, создаётся при первом запуске).
 * mobsAfterEnding: существа продолжают появляться и после концовки (по умолчанию выключено).
 * disableFlashes / disableScreenShake / disableJumpscares: смягчение эффектов для тех, кому тяжело.
 */
public final class GlitchConfig {
    public static boolean mobsAfterEnding = false;
    public static boolean disableFlashes = false;
    public static boolean disableScreenShake = false;
    public static boolean disableJumpscares = false;

    private GlitchConfig() {}

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("glitchmod.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
            } else {
                Files.writeString(file,
                        "# Glitch mod settings\n"
                                + "# Creatures keep appearing after the ending (true/false)\n"
                                + "mobsAfterEnding=false\n"
                                + "# Turn off white flashes / screen shake / loud jumpscare screens\n"
                                + "disableFlashes=false\n"
                                + "disableScreenShake=false\n"
                                + "disableJumpscares=false\n");
            }
        } catch (IOException ignored) {
            // настройки по умолчанию
        }
        mobsAfterEnding = Boolean.parseBoolean(p.getProperty("mobsAfterEnding", "false"));
        disableFlashes = Boolean.parseBoolean(p.getProperty("disableFlashes", "false"));
        disableScreenShake = Boolean.parseBoolean(p.getProperty("disableScreenShake", "false"));
        disableJumpscares = Boolean.parseBoolean(p.getProperty("disableJumpscares", "false"));
    }
}
