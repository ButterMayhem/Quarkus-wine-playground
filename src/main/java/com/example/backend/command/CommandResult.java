package com.example.backend.command;

public record CommandResult(int exitCode, String output, String error) {
    public static final String RESPONSE_COMMAND_EXIT_CODE = "exitCode";
    public static final String RESPONSE_COMMAND_ERROR = "error";
    public static final String RESPONSE_COMMAND_OUTPUT = "output";
}



