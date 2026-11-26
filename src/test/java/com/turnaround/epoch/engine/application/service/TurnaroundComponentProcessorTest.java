package com.turnaround.epoch.engine.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.turnaround.epoch.engine.application.port.out.ComponentLeaseStore;
import com.turnaround.epoch.engine.application.service.LeaseHeartbeatManager.LeaseHandle;
import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import com.turnaround.epoch.engine.domain.TurnaroundStage;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TurnaroundComponentProcessorTest {

    private ComponentLeaseStore leaseStore;
    private LeaseHeartbeatManager heartbeatManager;
    private StageTransitionService stageTransitionService;
    private UnitStepSimulator unitStepSimulator;
    private Clock clock;
    private TurnaroundComponentProcessor processor;

    @BeforeEach
    void setUp() {
        leaseStore = mock(ComponentLeaseStore.class);
        heartbeatManager = mock(LeaseHeartbeatManager.class);
        stageTransitionService = mock(StageTransitionService.class);
        unitStepSimulator = mock(UnitStepSimulator.class);
        when(unitStepSimulator.simulateUnitStep(any(), any(Integer.class)))
                .thenReturn("{}");
        clock = Clock.fixed(Instant.parse("2026-11-23T14:00:00Z"), ZoneOffset.UTC);

        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future = mock(ScheduledFuture.class);
        when(heartbeatManager.startHeartbeat(any(), any(), any(Long.class), any(Duration.class), any(Duration.class)))
                .thenReturn(new LeaseHandle(new AtomicBoolean(true), future));

        processor = new TurnaroundComponentProcessor(
                leaseStore,
                heartbeatManager,
                stageTransitionService,
                unitStepSimulator,
                clock,
                10 // max components per poll
        );
    }

    @Test
    void resumesFromSavedCheckpointAndSavesNextCheckpointWithEpoch() {
        UUID componentId = UUID.randomUUID();
        Instant deadline = clock.instant().plusSeconds(300);

        // Resuming from unit 100, next unit processed is 101
        TurnaroundComponentState takeoverComponent = component(
                componentId, "SA-402", TurnaroundStage.BAGGAGE, 2,
                deadline, deadline.minusSeconds(60), 100, 125,
                "{\"lastUnit\":100}", "worker-B",
                clock.instant().plusSeconds(10), 4L
        );

        when(leaseStore.saveCheckpointFenced(
                eq(componentId),
                eq("worker-B"),
                eq(4L),
                eq(101),
                any(String.class),
                eq(clock.instant())
        )).thenReturn(true);

        processor.executeComponent(takeoverComponent);

        verify(leaseStore).saveCheckpointFenced(
                eq(componentId),
                eq("worker-B"),
                eq(4L),
                eq(101),
                any(String.class),
                eq(clock.instant())
        );
    }

    @Test
    void stopsImmediatelyWhenFencingRejectsStaleEpochWrite() {
        UUID componentId = UUID.randomUUID();
        Instant deadline = clock.instant().plusSeconds(300);

        TurnaroundComponentState staleWorkerComponent = component(
                componentId, "SA-402", TurnaroundStage.BAGGAGE, 2,
                deadline, deadline.minusSeconds(60), 100, 150,
                "{\"lastUnit\":100}", "worker-B",
                clock.instant().plusSeconds(10), 3L
        );

        when(leaseStore.saveCheckpointFenced(
                eq(componentId),
                eq("worker-B"),
                eq(3L),
                eq(101),
                any(String.class),
                any(Instant.class)
        )).thenReturn(false);

        processor.executeComponent(staleWorkerComponent);

        // Should not proceed to unit 150 after epoch rejection at 125
        verify(leaseStore, never()).saveCheckpointFenced(
                eq(componentId),
                eq("worker-B"),
                eq(3L),
                eq(150),
                any(String.class),
                any(Instant.class)
        );
    }

    @Test
    void skipsExecutionWhenPushbackDeadlineAlreadyPassed() {
        UUID componentId = UUID.randomUUID();
        Instant pastDeadline = clock.instant().minusSeconds(5);

        TurnaroundComponentState expiredComponent = component(
                componentId, "SA-402", TurnaroundStage.LOADSHEET, 3,
                pastDeadline, pastDeadline.minusSeconds(10), 20, 60,
                "{}", "worker-B",
                clock.instant().plusSeconds(10), 2L
        );

        processor.executeComponent(expiredComponent);

        verify(leaseStore, never()).saveCheckpointFenced(
                any(), any(), any(Long.class), any(Integer.class), any(), any()
        );
    }

    private TurnaroundComponentState component(
            UUID componentId,
            String flightNumber,
            TurnaroundStage stage,
            int stageOrder,
            Instant pushbackDeadline,
            Instant stageDeadline,
            int lastCompletedUnit,
            int totalUnits,
            String checkpointPayload,
            String leaseOwner,
            Instant leaseExpiresAt,
            long leaseEpoch) {
        TurnaroundComponentState component = new TurnaroundComponentState();
        component.setComponentId(componentId);
        component.setFlightNumber(flightNumber);
        component.setStageName(stage);
        component.setStageOrder(stageOrder);
        component.setStatus(ComponentStatus.IN_PROGRESS);
        component.setPushbackDeadlineAt(pushbackDeadline);
        component.setStageDeadlineAt(stageDeadline);
        component.setLastCompletedUnit(lastCompletedUnit);
        component.setTotalUnits(totalUnits);
        component.setCheckpointPayload(checkpointPayload);
        component.setLeaseOwner(leaseOwner);
        component.setLeaseExpiresAt(leaseExpiresAt);
        component.setLeaseEpoch(leaseEpoch);
        return component;
    }
}
