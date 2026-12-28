package dev.maceswap;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

// Настройки мода, сохраняются в config/maceswap.properties
class Settings {
    static boolean mace = true;
    static boolean fallOnly = true;
    static boolean shield = true;
    static boolean vault = true;
    static boolean spear = true;
    static boolean swap = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("maceswap.properties");

    static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader in = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(in);
            mace = Boolean.parseBoolean(p.getProperty("mace", "true"));
            fallOnly = Boolean.parseBoolean(p.getProperty("fallOnly", "true"));
            shield = Boolean.parseBoolean(p.getProperty("shield", "true"));
            vault = Boolean.parseBoolean(p.getProperty("vault", "true"));
            spear = Boolean.parseBoolean(p.getProperty("spear", "true"));
            swap = Boolean.parseBoolean(p.getProperty("swap", "true"));
        } catch (IOException ignored) {
            // остаются настройки по умолчанию
        }
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("mace", String.valueOf(mace));
        p.setProperty("fallOnly", String.valueOf(fallOnly));
        p.setProperty("shield", String.valueOf(shield));
        p.setProperty("vault", String.valueOf(vault));
        p.setProperty("spear", String.valueOf(spear));
        p.setProperty("swap", String.valueOf(swap));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "MaceSwap");
        } catch (IOException ignored) {
            // не критично
        }
    }
}
