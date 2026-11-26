package com.turnaround.epoch.engine.application.dto;

import java.time.Instant;
import java.util.UUID;

public record ComponentRow(
        UUID componentId,
        String flightNumber,
        String stageName,
        int stageOrder,
        String status,
        int lastCompletedUnit,
        int totalUnits,
        Double weightKg,
        String destination,
        String uldId,
        String lastScanTimestamp,
        String currentAction,
        String leaseOwner,
        long leaseEpoch,
        Instant leaseExpiresAt,
        Instant pushbackDeadlineAt,
        Instant stageDeadlineAt
) {}