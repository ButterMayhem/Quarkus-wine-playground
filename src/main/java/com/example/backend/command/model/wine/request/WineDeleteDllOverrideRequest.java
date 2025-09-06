package com.example.backend.command.model.wine.request;

public class WineDeleteDllOverrideRequest extends WineCommandRequest {
    private final String selectedItem;

    public WineDeleteDllOverrideRequest(String selectedItem, String wineEnvironmentName) {
        super(wineEnvironmentName);
        this.selectedItem = selectedItem;
    }

    public String getSelectedItem() {
        return selectedItem;
    }
}
