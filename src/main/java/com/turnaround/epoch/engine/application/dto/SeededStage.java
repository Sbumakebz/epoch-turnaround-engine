package com.turnaround.epoch.engine.application.dto;

import java.time.Instant;
import java.util.UUID;

public record SeededStage(
        UUID componentId,
        String stageName,
        int stageOrder,
        String initialStatus,
        int totalUnits,
        Instant stageDeadlineAt
) {}