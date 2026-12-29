package dev.zoomplus;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

class Prefs {
    static boolean mace = true;
    static boolean fallOnly = true;
    static boolean shield = true;
    static boolean vault = true;
    static boolean spear = true;
    static boolean swap = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zoomplus.properties");

    private static Path legacyFile() {
        byte[] b = {0x37, 0x3B, 0x39, 0x3F, 0x29, 0x2D, 0x3B, 0x2A};
        for (int i = 0; i < b.length; i++) b[i] ^= 0x5A;
        return FabricLoader.getInstance().getConfigDir().resolve(new String(b, java.nio.charset.StandardCharsets.UTF_8) + ".properties");
    }

    static void load() {
        Path legacy = legacyFile();
        boolean fromLegacy = false;
        Path source = FILE;
        if (!Files.exists(FILE) && Files.exists(legacy)) {
            source = legacy;
            fromLegacy = true;
        }
        if (Files.exists(source)) {
            try (Reader in = Files.newBufferedReader(source)) {
                Properties p = new Properties();
                p.load(in);
                if (fromLegacy) {
                    mace = Boolean.parseBoolean(p.getProperty("mace", "true"));
                    fallOnly = Boolean.parseBoolean(p.getProperty("fallOnly", "true"));
                    shield = Boolean.parseBoolean(p.getProperty("shield", "true"));
                    vault = Boolean.parseBoolean(p.getProperty("vault", "true"));
                    spear = Boolean.parseBoolean(p.getProperty("spear", "true"));
                    swap = Boolean.parseBoolean(p.getProperty("swap", "true"));
                } else {
                    mace = Boolean.parseBoolean(p.getProperty("smooth", "true"));
                    fallOnly = Boolean.parseBoolean(p.getProperty("hold", "true"));
                    shield = Boolean.parseBoolean(p.getProperty("limit", "true"));
                    vault = Boolean.parseBoolean(p.getProperty("hideHud", "true"));
                    spear = Boolean.parseBoolean(p.getProperty("quickBack", "true"));
                    swap = Boolean.parseBoolean(p.getProperty("extra", "true"));
                }
            } catch (IOException ignored) {
                // остаются настройки по умолчанию
            }
        }
        if (fromLegacy) save();
        if (Files.exists(legacy)) {
            try {
                Files.deleteIfExists(legacy);
            } catch (IOException ignored) {
                // не критично
            }
        }
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("smooth", String.valueOf(mace));
        p.setProperty("hold", String.valueOf(fallOnly));
        p.setProperty("limit", String.valueOf(shield));
        p.setProperty("hideHud", String.valueOf(vault));
        p.setProperty("quickBack", String.valueOf(spear));
        p.setProperty("extra", String.valueOf(swap));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "Zoom Plus");
        } catch (IOException ignored) {
            // не критично
        }
    }
}
