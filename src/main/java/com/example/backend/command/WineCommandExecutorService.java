package com.example.backend.command;

import com.example.backend.command.model.wine.CreateWineEnvironmentCommandInternal;
import com.example.backend.command.model.wine.IsWinePresentCommand;
import com.example.backend.command.model.wine.WineRunExeCommandInternal;
import com.example.backend.command.model.wine.request.WineAddDllOverrideRequest;
import com.example.backend.command.model.wine.template.WineCommandTemplateInternal;
import com.example.backend.db.WineEnvironmentEntity;
import com.example.backend.translation.TranslationPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.commons.io.FileUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class WineCommandExecutorService {
    private final Logger logger = Logger.getLogger(WineCommandExecutorService.class.getName());

    CommandExecutor commandExecutor;

    TranslationPort translationPort;

    @Inject
    public WineCommandExecutorService(CommandExecutor commandExecutor, TranslationPort translationPort) {
        this.commandExecutor = commandExecutor;
        this.translationPort = translationPort;
    }


    public CommandResult executeCreateWineEnvironment(CreateWineEnvironmentCommandInternal command) {
        logger.info("Executing createEnvironment:");

        if (Files.notExists(command.getWinePrefix().getWinePrefixWithoutCustomSuffix())) {
            throw new RuntimeException(String.format("Directory %s does not exist", command.getWinePrefix()));
        }

        if (WineEnvironmentEntity.findById(command.getWinePrefix().getWineEnvironmentName()) != null || Files.exists(command.getWinePrefix().getWinePrefixPath())) {
            logger.info("WineEnvironmentEntity already exists with prefix: " + command.getWinePrefix());
            return new CommandResult(-1, "",
                    translationPort.translate("WineEnvironmentExistsAlready") + command.getWinePrefix());
        }
        try {
            Files.createDirectory(command.getWinePrefix().getWinePrefixPath());
        } catch (IOException e) {
            logger.log(Level.WARNING, "Unable to create directory: " + command.getWinePrefix(), e);
            return new CommandResult(-1, "",
                    translationPort.translate("UnableToCreateDirectory") + command.getWinePrefix() + " " + e.getMessage());
        }
        final CommandResult result = commandExecutor.execute(command);

        logger.info("Result of createEnvironment command: " + result);

        if (result.exitCode() == 0) {
            logger.info("Persisting wineprefix: " + command.getWinePrefix());
            WineEnvironmentEntity wineEnvironmentEntity = new WineEnvironmentEntity();
            wineEnvironmentEntity.winePrefix = command.getWinePrefix().getWinePrefixPath().toString();
            wineEnvironmentEntity.wineEnvironmentName = command.getWinePrefix().getWineEnvironmentName();
            WineEnvironmentEntity.persist(wineEnvironmentEntity);

            try {
                Files.createFile(command.getWinePrefix().getWinePrefixPath().resolve("myapp.lock"));
            } catch (IOException e) {
                logger.log(Level.WARNING, "Unable to create lock file: {0}, ex {1}",
                        new Object[]{command.getWinePrefix(), e});
                return new CommandResult(-1, "",
                        translationPort.translate("UnableToCreateDirectory") + command.getWinePrefix() + " " + e.getMessage());
            }
        }
        return new CommandResult(0, translationPort.translate("WineEnvironmentCreated"), "");
    }

    public CommandResult getWineVersion() {
        return commandExecutor.execute(new IsWinePresentCommand());
    }

    public CommandResult runExe(final WineRunExeCommandInternal wineRunExeCommand) {
        return commandExecutor.execute(wineRunExeCommand);
    }

    public CommandResult deleteWineEnvironment(WineCommandTemplateInternal command) {
        final WineEnvironmentEntity wineEnvironmentEntity =
                WineEnvironmentEntity.findById(command.getWinePrefix().getWineEnvironmentName());
        if (wineEnvironmentEntity == null) {
            logger.log(Level.WARNING, "WineEnvironmentEntity does not exist: " + command.getWinePrefix());
            return new CommandResult(-1, "",
                    translationPort.translate("NoSuchWineEnvironmentExists") + command.getWinePrefix());
        }

        if (!Files.exists(Path.of(wineEnvironmentEntity.winePrefix))) {
            logger.log(Level.WARNING, "WineEnvironmentEntity or folder does not exist: " + command.getWinePrefix());
            return new CommandResult(-1, "",
                    translationPort.translate("NoSuchWineEnvironmentExists") + command.getWinePrefix());
        }

        try {
            FileUtils.deleteDirectory(command.getWinePrefix().getWinePrefixWithoutCustomSuffix().toFile());
        } catch (IOException e) {
            logger.log(Level.WARNING, "Unable to delete directory: " + command.getWinePrefix(), e);
            return new CommandResult(-1, "",
                    translationPort.translate("WineEnvironmentDeletionFailed") + command.getWinePrefix());
        }
        WineEnvironmentEntity.deleteById(wineEnvironmentEntity.wineEnvironmentName);
        return new CommandResult(0, "WineEnvironmentSuccessfullyDeleted", "");
    }

    public CommandResult addDllOverride(WineAddDllOverrideRequest command) {
        WineEnvironmentEntity wineEnvironmentEntity =
                WineEnvironmentEntity.findById(command.getWineEnvironmentName());

        wineEnvironmentEntity.dllOverrides.add(command.getDllName() + "=" + translateDllOverride(command.getDllOverride()) + ";");
        return new CommandResult(0, "WineDllOverrideAdded", "");
    }

    public Map<String, String> getDllOverrides() {
        return Map.of("native", "n",
                "builtin", "b",
                "native,builtin", "n,b",
                "builtin,native", "b,n");
    }

    private String translateDllOverride(String dllOverride) {
        if (!getDllOverrides().containsKey(dllOverride)) {
            throw new IllegalArgumentException("DllOverride not found: " + dllOverride);
        }
        return getDllOverrides().get(dllOverride.trim().toLowerCase());
    }

    public CommandResult deleteDllOverride(String wineEnvironmentName, String selectedItem) {
        WineEnvironmentEntity wineEnvironmentEntity =
                WineEnvironmentEntity.findById(wineEnvironmentName);

        wineEnvironmentEntity.dllOverrides.remove(selectedItem);
        wineEnvironmentEntity.persistAndFlush();
        return new CommandResult(0, "WineDllOverrideDeleted", "");
    }
}
