package com.example.backend.command.adapter;


import com.example.backend.command.CommandExecutor;
import com.example.backend.command.CommandResult;
import com.example.backend.command.model.Command;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class CommandExecutorAdapter implements CommandExecutor {
    private final Logger logger = Logger.getLogger(CommandExecutorAdapter.class.getName());

    @Override
    public CommandResult execute(Command command) {
        final String resultCommand = command.getResultCommand();
        ProcessBuilder processBuilder = new ProcessBuilder();
        processBuilder.command("bash", "-c", resultCommand);

        StringBuilder output = new StringBuilder();
        StringBuilder errorOutput = new StringBuilder();
        int exitCode = -1;
        try {
            Process process = processBuilder.start();
            BufferedReader stdInput = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader stdError = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            exitCode = process.waitFor();
            String buffer;
            logger.log(Level.INFO, "Standard Output for resultCommand {0}:", resultCommand);
            while ((buffer = stdInput.readLine()) != null) {
                logger.info(buffer);
                output.append(buffer);
            }

            logger.log(Level.INFO, "Error Output for resultCommand {0}:", resultCommand);
            while ((buffer = stdError.readLine()) != null) {
                logger.info(buffer);
                errorOutput.append(buffer);
            }
            logger.log(Level.INFO, "resultCommand {0} executed with exit code {1} ", new Object[]{resultCommand,
                    exitCode});

        } catch (IOException | InterruptedException e) {
            logger.log(Level.SEVERE, "Exception occurred: " + e.getMessage(), e);
            Thread.currentThread().interrupt();
        }
        return new CommandResult(exitCode, output.toString(), errorOutput.toString());
    }
}
