package dev.zoomplus;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

class Prefs {
    static boolean smooth = true;
    static boolean hold = true;
    static boolean fov = true;
    static boolean overlay = true;
    static boolean quickBack = true;
    static boolean extra = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zoomplus.properties");
    private static final String[] KEYS = {"smooth", "hold", "fov", "overlay", "quickBack", "extra"};
    private static final byte[] OLD_NAME = {
            0x37, 0x3B, 0x39, 0x3F, 0x29, 0x2D, 0x3B, 0x2A};
    private static final byte[] OLD_KEYS = {
            0x37, 0x3B, 0x39, 0x3F, 0x76, 0x3C, 0x3B, 0x36, 0x36, 0x15, 0x34, 0x36, 0x23, 0x76,
            0x29, 0x32, 0x33, 0x3F, 0x36, 0x3E, 0x76, 0x2C, 0x3B, 0x2F, 0x36, 0x2E, 0x76,
            0x29, 0x2A, 0x3F, 0x3B, 0x28, 0x76, 0x29, 0x2D, 0x3B, 0x2A};

    private static String decode(byte[] raw) {
        byte[] b = raw.clone();
        for (int i = 0; i < b.length; i++) b[i] ^= 0x5A;
        return new String(b, StandardCharsets.UTF_8);
    }

    static void load() {
        Path old = FabricLoader.getInstance().getConfigDir().resolve(decode(OLD_NAME) + ".properties");
        boolean fromOld = false;
        Path source = FILE;
        if (!Files.exists(FILE) && Files.exists(old)) {
            source = old;
            fromOld = true;
        }
        Properties p = new Properties();
        if (Files.exists(source)) {
            try (Reader in = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
                p.load(in);
            } catch (IOException ignored) {
                // остаются настройки по умолчанию
            }
        }
        if (fromOld) {
            String[] oldKeys = decode(OLD_KEYS).split(",");
            for (int i = 0; i < KEYS.length && i < oldKeys.length; i++) {
                p.setProperty(KEYS[i], p.getProperty(oldKeys[i], "true"));
            }
        }
        boolean[] v = {
                Boolean.parseBoolean(p.getProperty(KEYS[0], "true")),
                Boolean.parseBoolean(p.getProperty(KEYS[1], "true")),
                Boolean.parseBoolean(p.getProperty(KEYS[2], "true")),
                Boolean.parseBoolean(p.getProperty(KEYS[3], "true")),
                Boolean.parseBoolean(p.getProperty(KEYS[4], "true")),
                Boolean.parseBoolean(p.getProperty(KEYS[5], "true"))};
        smooth = v[0];
        hold = v[1];
        fov = v[2];
        overlay = v[3];
        quickBack = v[4];
        extra = v[5];
        if (fromOld) save();
        if (Files.exists(old)) {
            try {
                Files.deleteIfExists(old);
            } catch (IOException ignored) {
                // не критично
            }
        }
    }

    static void save() {
        boolean[] v = {smooth, hold, fov, overlay, quickBack, extra};
        Properties p = new Properties();
        for (int i = 0; i < KEYS.length; i++) {
            p.setProperty(KEYS[i], String.valueOf(v[i]));
        }
        try (Writer out = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
            p.store(out, "Zoom");
        } catch (IOException ignored) {
            // не критично
        }
    }
}
