package com.example.command;

import com.example.command.db.WineEnvironmentEntity;
import com.example.command.model.wine.CreateWineEnvironmentCommand;
import com.example.command.model.wine.IsWinePresentCommand;
import com.example.command.model.wine.WineRunExeCommand;
import com.example.translation.TranslationPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class WineCommandExecutorService {
    private final Logger logger = Logger.getLogger(WineCommandExecutorService.class.getName());
    @Inject
    CommandExecutor commandExecutor;

    @Inject
    TranslationPort translationPort;

    public CommandResult executeCreateWineEnvironment(CreateWineEnvironmentCommand command) {
        logger.info("Executing createEnvironment:");
        if (Files.notExists(command.getWinePrefix().getWinePrefixWithoutCustomSuffix())) {
            throw new RuntimeException(String.format("Directory %s does not exist", command.getWinePrefix()));
        }

        if (WineEnvironmentEntity.findById(command.getWinePrefix().getWinePrefixPath().toString()) != null) {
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
        return commandExecutor.execute(command);
    }

    public CommandResult getWineVersion() {
        return commandExecutor.execute(new IsWinePresentCommand());
    }

    public CommandResult runExe(final WineRunExeCommand wineRunExeCommand) {
        return commandExecutor.execute(wineRunExeCommand);
    }
}
