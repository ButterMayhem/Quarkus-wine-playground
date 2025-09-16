package com.example.backend.filehandler;

import com.example.backend.command.CommandExecutor;
import com.example.backend.command.CommandResult;
import com.example.backend.command.model.filehandling.RunnerDownloadResult;
import com.example.backend.command.model.filehandling.SetDefaultApplicationCommand;
import com.example.backend.command.model.filehandling.UpdateMimeDatabaseCommand;
import com.example.backend.db.WineRunnerEntity;
import com.example.backend.filehandler.model.FileHandler;
import com.example.backend.filehandler.model.runner.Kron4ekTkgRunner;
import com.example.backend.filehandler.model.runner.ProtonGeRunner;
import com.example.backend.filehandler.model.runner.RunnerPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collection;
import java.util.logging.Level;
import java.util.logging.Logger;


@ApplicationScoped
public class FileHandlerFilesystemService {
    CommandExecutor commandExecutor;

    ProtonGeRunner protonGeRunner;
    Kron4ekTkgRunner kron4ekTkgRunner;

    private final Logger logger = Logger.getLogger(FileHandlerFilesystemService.class.getName());

    @Inject
    public FileHandlerFilesystemService(CommandExecutor commandExecutor, ProtonGeRunner protonGeRunner,
                                        Kron4ekTkgRunner kron4ekTkgRunner) {
        this.commandExecutor = commandExecutor;
        this.protonGeRunner = protonGeRunner;
        this.kron4ekTkgRunner = kron4ekTkgRunner;
    }

    public CommandResult register() {
        try {
            createDesktopFile(FileHandlerPathConstants.fileHandler);
            createMimeFile(FileHandlerPathConstants.fileHandler);
            updateMimeDatabase();
            setDefaultApplication(FileHandlerPathConstants.fileHandler);
            return new CommandResult(0, "Registered for MIME types.", "");
        } catch (IOException e) {
            logger.log(Level.WARNING, "Registration of file handler failed, exception {0}", e);
            return new CommandResult(-1, "", "Registration of file handler failed, exception " + e.getMessage());
        }
    }

    @Transactional
    public RunnerDownloadResult downloadLatestRunner(RunnerPort runner) {
        final RunnerDownloadResult result = runner.downloadLatestRunner();
        WineRunnerEntity wineRunnerEntity = new WineRunnerEntity();
        wineRunnerEntity.runnerName = result.name();
        wineRunnerEntity.runnerPath = result.absolutePath();
        wineRunnerEntity.runnerExePath = getWineFileFromRunnerPath(wineRunnerEntity.runnerPath).getAbsolutePath();
        wineRunnerEntity.persistAndFlush();
        return result;
    }

    private File getWineFileFromRunnerPath(String absolutePathToRunnerDirectory) {
        Collection<File> files = FileUtils.listFiles(new File(absolutePathToRunnerDirectory), null, true);
        for (File file : files) {
            if (file.getParentFile().getName().equals("bin") && file.getName().equals("wine")) {
                return file;
            }
        }
        throw new RuntimeException("Failed to find wine executable in directory and subdirectories " + absolutePathToRunnerDirectory);
    }

    private void createDesktopFile(FileHandler fileHandler) throws IOException {
        Files.write(FileHandlerPathConstants.APP_OS_REGISTRATION_DESKTOP_FILE_PATH, ("[Desktop Entry]\n" +
                "Version=1.0\n" +
                "Name=" + fileHandler.name() + "\n" +
                "Exec=" + fileHandler.execCommand() + " %f\n" +
                "Type=Application\n" +
                "MimeType=" + fileHandler.mimeType() + ";\n").getBytes());
    }


    private void createMimeFile(FileHandler fileHandler) throws IOException {
        Files.write(FileHandlerPathConstants.APP_OS_REGISTRATION_MIME_PATH, String.format("""
                "<?xml version=\\"1.0\\" encoding=\\"UTF-8\\"?>\\n" +
                                         "<mime-info xmlns=\\"http://www.freedesktop.org/standards/shared-mime-info\\">\\n" +
                                         "    <mime-type type=\\"application/x-%s\\">\\n" +
                                         "        <comment>%s File</comment>\\n" +
                                         "        <glob pattern=\\"*.%s\\"/>\\n" +
                                         "    </mime-type>\\n" +
                                         "</mime-info>\\n"
                """, fileHandler.mimeType(), fileHandler.name(), fileHandler.mimeType()).getBytes());
    }

    private void updateMimeDatabase() throws IOException {
        commandExecutor.execute(new UpdateMimeDatabaseCommand());
    }

    private void setDefaultApplication(FileHandler fileHandler) throws IOException {
        commandExecutor.execute(new SetDefaultApplicationCommand(fileHandler));
    }
}

