package com.turnaround.epoch.engine.application.port.out;

import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface ComponentLeaseStore {

    Optional<TurnaroundComponentState> claimOrTakeOver(
            String workerId,
            Instant now,
            Instant newLeaseExpiry);

    boolean extendLease(
            UUID componentId,
            String workerId,
            long expectedEpoch,
            Instant now,
            Instant newLeaseExpiry);

    boolean saveCheckpointFenced(
            UUID componentId,
            String workerId,
            long expectedEpoch,
            int completedUnit,
            String checkpointJson,
            Instant now);
}
