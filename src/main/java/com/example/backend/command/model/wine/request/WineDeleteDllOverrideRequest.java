package com.example.backend.command.model.wine.request;

public class WineDeleteDllOverrideRequest extends WineCommandRequest {
    private final String selectedItem;

    public WineDeleteDllOverrideRequest(String selectedItem, String winePrefix, String wineEnvironmentName) {
        super(wineEnvironmentName, winePrefix);
        this.selectedItem = selectedItem;
    }

    public String getSelectedItem() {
        return selectedItem;
    }
}
