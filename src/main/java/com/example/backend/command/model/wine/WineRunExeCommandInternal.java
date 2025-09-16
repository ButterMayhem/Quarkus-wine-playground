package com.example.backend.command.model.wine;

import com.example.backend.command.model.Command;
import com.example.backend.db.WineEnvironmentEntity;

public class WineRunExeCommandInternal implements Command {
    private final String absoluteExePath;
    private final WineEnvironmentEntity wineEnvironmentEntity;

    public WineRunExeCommandInternal(WineEnvironmentEntity wineEnvironmentEntity, String absoluteExePath) {
        this.absoluteExePath = absoluteExePath;
        this.wineEnvironmentEntity = wineEnvironmentEntity;
    }

    @Override
    public String getResultCommand() {
        final String wineRunnerExe;
        if (wineEnvironmentEntity.wineRunnerEntity == null) {
            // Use installed wine if no runner is present
            //wineRunnerExe = "wine";
            throw new RuntimeException("wine runner entity is null");
        } else {
            wineRunnerExe = wineEnvironmentEntity.wineRunnerEntity.runnerExePath;
        }
        return String.format("WINEPREFIX=%s %s %s", this.wineEnvironmentEntity.winePrefix, wineRunnerExe,
                this.absoluteExePath);
    }
}
