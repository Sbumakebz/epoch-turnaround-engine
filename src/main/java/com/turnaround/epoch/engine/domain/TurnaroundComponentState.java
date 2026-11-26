package com.turnaround.epoch.engine.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TurnaroundComponentState {

    private UUID componentId;
    private String flightNumber;
    private LocalDate flightDate;
    private TurnaroundStage stageName;
    private int stageOrder;
    private ComponentStatus status;
    private Instant pushbackDeadlineAt;
    private Instant stageDeadlineAt;
    private int lastCompletedUnit;
    private int totalUnits;
    private String checkpointPayload;
    private String leaseOwner;
    private Instant leaseExpiresAt;
    private long leaseEpoch;
    private Double weightKg;
    private String destination;
    private String uldId;
    private String lastScanTimestamp;
    private String currentAction;
    private Instant createdAt;
    private Instant updatedAt;

    public Duration timeToPushback(Clock clock) {
        return Duration.between(clock.instant(), pushbackDeadlineAt);
    }

    public boolean isPushbackBreached(Clock clock) {
        return !clock.instant().isBefore(pushbackDeadlineAt);
    }

    public boolean isComplete() {
        return lastCompletedUnit >= totalUnits;
    }
}
