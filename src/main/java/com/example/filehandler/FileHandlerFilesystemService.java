package com.example.filehandler;

import com.example.command.CommandExecutor;
import com.example.command.CommandResult;
import com.example.command.model.filehandling.SetDefaultApplicationCommand;
import com.example.command.model.filehandling.UpdateMimeDatabaseCommand;
import com.example.filehandler.model.FileHandler;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class FileHandlerFilesystemService {
    @Inject
    CommandExecutor commandExecutor;

    private final Logger logger = Logger.getLogger(FileHandlerFilesystemService.class.getName());

    public CommandResult register(FileHandler fileHandler) {
        try {
            createDesktopFile(fileHandler);
            createMimeFile(fileHandler);
            updateMimeDatabase();
            setDefaultApplication(fileHandler);
            return new CommandResult(0, "Registered for MIME types.", "");
        } catch (IOException e) {
            logger.log(Level.WARNING, "Registration of file handler failed, exception {0}", e);
            return new CommandResult(-1, "", "Registration of file handler failed, exception " + e.getMessage());
        }
    }

    private void createDesktopFile(FileHandler fileHandler) throws IOException {
        createFileInHomeDirectory(String.format("/.local/share/applications/%s" +
                ".desktop", fileHandler.name()), "[Desktop Entry]\n" +
                "Version=1.0\n" +
                "Name=" + fileHandler.name() + "\n" +
                "Exec=" + fileHandler.execCommand() + " %f\n" +
                "Type=Application\n" +
                "MimeType=" + fileHandler.mimeType() + ";\n");
    }

    private void createFileInHomeDirectory(String fileHandler, String content) throws IOException {
        Path desktopFilePath = Path.of(System.getProperty("user.home")).resolve(fileHandler);
        Files.createFile(desktopFilePath);
        Files.write(desktopFilePath, content.getBytes());
        logger.log(Level.INFO, "Created desktop file {0} with content {1}", new Object[]{desktopFilePath, content});
    }

    private void createMimeFile(FileHandler fileHandler) throws IOException {
        createFileInHomeDirectory(String.format("/.local/share/mime/application/%s-x-%s" +
                ".xml", fileHandler.name(), fileHandler.mimeType()), String.format("""
                "<?xml version=\\"1.0\\" encoding=\\"UTF-8\\"?>\\n" +
                                         "<mime-info xmlns=\\"http://www.freedesktop.org/standards/shared-mime-info\\">\\n" +
                                         "    <mime-type type=\\"application/x-%s\\">\\n" +
                                         "        <comment>%s File</comment>\\n" +
                                         "        <glob pattern=\\"*.%s\\"/>\\n" +
                                         "    </mime-type>\\n" +
                                         "</mime-info>\\n"
                """, fileHandler.mimeType(), fileHandler.name(), fileHandler.mimeType()));
    }

    private void updateMimeDatabase() throws IOException {
        commandExecutor.execute(new UpdateMimeDatabaseCommand());
    }

    private void setDefaultApplication(FileHandler fileHandler) throws IOException {
        commandExecutor.execute(new SetDefaultApplicationCommand(fileHandler));
    }
}

