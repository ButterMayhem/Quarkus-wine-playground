package com.example.command;

import java.util.List;

public record CommandResult(int exitCode, String output, String error, List<String> additionalParams) {
    public static final String RESPONSE_COMMAND_EXIT_CODE = "exitCode";
    public static final String RESPONSE_COMMAND_ERROR = "error";
    public static final String RESPONSE_COMMAND_OUTPUT = "output";

    public CommandResult(int exitCode, String output, String error, List<String> additionalParams) {
        this.exitCode = exitCode;
        this.output = output;
        this.error = error;
        this.additionalParams = additionalParams;
    }
    public CommandResult(int exitCode, String output, String error) {
        this(exitCode, output, error, null);
    }
}



