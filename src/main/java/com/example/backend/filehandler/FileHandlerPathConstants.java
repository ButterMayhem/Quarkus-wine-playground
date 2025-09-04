package com.example.backend.filehandler;

import com.example.backend.filehandler.model.FileHandler;

import java.nio.file.Path;

public class FileHandlerPathConstants {
    static final FileHandler fileHandler = new FileHandler("com.example.myapp",
            "curl http://localhost:8080/command/wine/runExe %U", "exe");
    public static final Path APP_OS_REGISTRATION_MIME_PATH = Path.of(String.format("%s/.local/share/mime/application" +
                    "/%s-x-%s.xml",
            System.getProperty("user.home"), fileHandler.name(), fileHandler.mimeType()));
    public static final Path APP_OS_REGISTRATION_DESKTOP_FILE_PATH = Path.of(String.format("%s/.local/share" +
                    "/applications/%s.desktop",
            System.getProperty("user.home"), fileHandler.name()));

    public static final Path BASE_APPDATA_PATH = Path.of(System.getProperty("user.home"), ".com.example.myapp");
    public static final Path RUNNER_APPDATA_PATH = BASE_APPDATA_PATH.resolve("Runners");
}
