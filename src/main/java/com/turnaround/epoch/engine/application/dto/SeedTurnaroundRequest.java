package com.turnaround.epoch.engine.application.dto;

public record SeedTurnaroundRequest(
        String flightNumber,
        long pushbackInSeconds,
        int baggageUnits,
        int loadsheetUnits
) {
    public SeedTurnaroundRequest {
        if (flightNumber == null || flightNumber.isBlank()) {
            flightNumber = "SA-402";
        }
        if (pushbackInSeconds <= 0) {
            pushbackInSeconds = 120;
        }
        if (baggageUnits <= 0) {
            baggageUnits = 180;
        }
        if (loadsheetUnits <= 0) {
            loadsheetUnits = 60;
        }
    }
}