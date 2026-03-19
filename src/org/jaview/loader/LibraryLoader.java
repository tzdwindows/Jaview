package org.jaview.loader;

import org.jaview.logging.JaviewLog;

import java.io.*;
import java.nio.file.*;
import java.util.Locale;

public class LibraryLoader {
    private static final String LIB_NAME = "jaview";

    public static void load() {
        try {
            String os = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);
            String arch = System.getProperty("os.arch").toLowerCase(Locale.ENGLISH);
            String suffix;
            String prefix = "";

            if (os.contains("win")) {
                suffix = ".dll";
            } else if (os.contains("mac")) {
                suffix = ".dylib";
                prefix = "lib";
            } else {
                suffix = ".so";
                prefix = "lib";
            }
            String platformDir = getPlatformDir(os, arch);
            String fileName = prefix + LIB_NAME + suffix;
            String jarPath = "/resources/" + platformDir + "/" + fileName;
            loadFromJar(jarPath, fileName);
        } catch (Exception e) {
            JaviewLog.logError("Failed to load Jaview native library", e);
        }
    }

    private static void loadFromJar(String path, String fileName) throws IOException {
        Path tempDir = Files.createTempDirectory("jaview_bin_");
        File tempFile = new File(tempDir.toFile(), fileName);
        tempFile.deleteOnExit();
        try (InputStream is = LibraryLoader.class.getResourceAsStream(path)) {
            if (is == null) {
                JaviewLog.logError("Library not found in JAR: " + path);
                return;
            }
            Files.copy(is, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        System.load(tempFile.getAbsolutePath());
    }

    private static String getPlatformDir(String os, String arch) {
        String osName = os.contains("win") ? "win" : (os.contains("mac") ? "macos" : "linux");
        String archName = (arch.contains("64")) ? "x64" : "x86";
        return osName + "-" + archName;
    }
}