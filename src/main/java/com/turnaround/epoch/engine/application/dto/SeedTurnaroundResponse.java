package com.turnaround.epoch.engine.application.dto;

import java.time.Instant;
import java.util.List;

public record SeedTurnaroundResponse(
        String flightNumber,
        Instant pushbackDeadlineAt,
        List<SeededStage> stages
) {}