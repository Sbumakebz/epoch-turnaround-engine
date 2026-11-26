package com.turnaround.epoch.engine.application.service;

import com.turnaround.epoch.engine.application.port.in.ComponentProcessingUseCase;
import com.turnaround.epoch.engine.application.port.out.ComponentLeaseStore;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class TurnaroundComponentProcessor implements ComponentProcessingUseCase {

    private static final Logger log = LoggerFactory.getLogger(TurnaroundComponentProcessor.class);
    private static final Duration LEASE_DURATION = Duration.ofSeconds(30);
    private static final Duration HEARTBEAT_INTERVAL = Duration.ofSeconds(5);

    private final ComponentLeaseStore leaseStore;
    private final LeaseHeartbeatManager heartbeatManager;
    private final StageTransitionService stageTransitionService;
    private final UnitStepSimulator unitStepSimulator;
    private final Clock clock;
    private final int maxComponentsPerPoll;

    public TurnaroundComponentProcessor(
            ComponentLeaseStore leaseStore,
            LeaseHeartbeatManager heartbeatManager,
            StageTransitionService stageTransitionService,
            UnitStepSimulator unitStepSimulator,
            Clock clock,
            @Value("${turnaround.worker.max-components-per-poll:10}") int maxComponentsPerPoll) {
        this.leaseStore = leaseStore;
        this.heartbeatManager = heartbeatManager;
        this.stageTransitionService = stageTransitionService;
        this.unitStepSimulator = unitStepSimulator;
        this.clock = clock;
        this.maxComponentsPerPoll = maxComponentsPerPoll;
    }

    @Override
    public void processNext(String workerId) {
        for (int processed = 0; processed < maxComponentsPerPoll; processed++) {
            Instant now = clock.instant();
            Optional<TurnaroundComponentState> claimed = leaseStore.claimOrTakeOver(
                    workerId,
                    now,
                    now.plus(LEASE_DURATION)
            );

            if (claimed.isEmpty() || !executeComponent(claimed.get(), workerId)) {
                return;
            }
        }
    }

    public void executeComponent(TurnaroundComponentState component) {
        executeComponent(component, component.getLeaseOwner());
    }

    private boolean executeComponent(TurnaroundComponentState component, String activeWorkerId) {
        UUID componentId = component.getComponentId();
        long epoch = component.getLeaseEpoch();
        String workerId = (activeWorkerId != null && !activeWorkerId.isBlank())
                ? activeWorkerId
                : component.getLeaseOwner();

        if (component.isPushbackBreached(clock)) {
            log.warn(
                    "Skipping componentId={} (flight={}, stage={}) — pushback deadline {} already passed",
                    componentId,
                    component.getFlightNumber(),
                    component.getStageName(),
                    component.getPushbackDeadlineAt()
            );
            return false;
        }

        if (component.getLastCompletedUnit() >= component.getTotalUnits()) {
            stageTransitionService.advanceSingleComponent(componentId, workerId, epoch);
            return true;
        }

        int nextUnit = component.getLastCompletedUnit() + 1;

        try (LeaseHeartbeatManager.LeaseHandle lease = heartbeatManager.startHeartbeat(
                componentId,
                workerId,
                epoch,
                HEARTBEAT_INTERVAL,
                LEASE_DURATION)) {

            if (!lease.isValid()) {
                log.warn(
                        "Aborting componentId={} epoch={} — lease lost to another processor",
                        componentId,
                        epoch
                );
                return false;
            }

            if (component.isPushbackBreached(clock)) {
                log.warn(
                        "Deadline reached for componentId={} at unit={}/{}",
                        componentId,
                        component.getLastCompletedUnit(),
                        component.getTotalUnits()
                );
                return false;
            }

            String payloadJson = unitStepSimulator.simulateUnitStep(component, nextUnit);
            Instant saveTime = clock.instant();
            boolean saved = leaseStore.saveCheckpointFenced(
                    componentId,
                    workerId,
                    epoch,
                    nextUnit,
                    payloadJson,
                    saveTime
            );

            if (!saved) {
                lease.markLost();
                log.warn(
                        "Fencing rejected checkpoint save for componentId={} unit={} epoch={}",
                        componentId,
                        nextUnit,
                        epoch
                );
                return false;
            }

            log.info(
                    "Checkpointed componentId={} flight={} stage={} unit={}/{} epoch={}",
                    componentId,
                    component.getFlightNumber(),
                    component.getStageName(),
                    nextUnit,
                    component.getTotalUnits(),
                    epoch
            );

            if (nextUnit >= component.getTotalUnits()) {
                stageTransitionService.advanceSingleComponent(componentId, workerId, epoch);
                return true;
            }
            return false;
        } catch (DataAccessException | IllegalStateException | IllegalArgumentException ex) {
            log.error("Error processing componentId={} epoch={}", componentId, epoch, ex);
            return false;
        }
    }
}
