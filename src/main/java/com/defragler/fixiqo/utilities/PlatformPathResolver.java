package com.defragler.fixiqo.utilities;

import com.defragler.fixiqo.exceptions.*;
import com.defragler.fixiqo.exceptions.enums.*;

import java.nio.file.*;

public final class PlatformPathResolver {

    private static final String APPLICATION_NAME = "Fixiqo";
    
    private static final String DATABASE_FILE = "Database.db";
    private static final String SESSION_FILE = "Session.json";
    private static final String LOG_FILE = "Logs.log";

    private PlatformPathResolver() { }

    public static Path getApplicationDirectory() {

        String os = System.getProperty("os.name").toLowerCase();
        Path path;

        if (os.contains("win")) {
            path = Paths.get(
                  System.getenv("APPDATA"),
                  APPLICATION_NAME
            );

        } else if (os.contains("mac")) {
            path = Paths.get(
                  System.getProperty("user.home"),
                  "Library",
                  "Application Support",
                  APPLICATION_NAME
            );

        } else {
            path = Paths.get(
                  System.getProperty("user.home"),
                  "." + APPLICATION_NAME.toLowerCase()
            );
        }

        ensureDirectoryExists(path);

        return path;
    }

    public static Path getDatabasePath() {
        return getApplicationDirectory().resolve(DATABASE_FILE);
    }

    public static Path getSessionPath() {
        return getApplicationDirectory().resolve(SESSION_FILE);
    }

    public static Path getLogFilePath() {
        return getApplicationDirectory().resolve(LOG_FILE);
    }

    private static void ensureDirectoryExists(Path path) {
        try {
            Files.createDirectories(path);

        } catch (Exception e) {
            throw new UtilityException(
                  ExceptionLevel.ERROR,
                  "Cannot create application directory: " + path,
                  e
            );
        }
    }
}