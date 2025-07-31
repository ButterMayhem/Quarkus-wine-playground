package com.example.command.model.wine;

import com.example.command.model.WineCommandTemplate;

import java.util.List;

public class CreateWineEnvironmentCommand extends WineCommandTemplateInternal {
    public CreateWineEnvironmentCommand(WineCommandTemplate template) {
        super(new WinePrefix(template.getWinePrefix()), List.of(template.getArgs()));
    }
}
