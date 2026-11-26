package com.turnaround.epoch.engine.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.turnaround.epoch.engine.application.port.out.TurnaroundComponentStore;
import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import com.turnaround.epoch.engine.domain.TurnaroundStage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StageTransitionService {

    private static final List<String> DESTINATIONS = List.of("JNB", "CPT", "DUR");
    private static final DateTimeFormatter SCAN_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @FunctionalInterface
    private interface StageStepMutation {
        void apply(TurnaroundComponentState component, int unit, String nowScan, int bucket);
    }

    private static final Map<TurnaroundStage, StageStepMutation> STAGE_STEP_MUTATIONS = buildStageStepMutations();

    private static Map<TurnaroundStage, StageStepMutation> buildStageStepMutations() {
        Map<TurnaroundStage, StageStepMutation> mutations = new EnumMap<>(TurnaroundStage.class);
        mutations.put(TurnaroundStage.MANIFEST, (component, unit, nowScan, bucket) -> {
            component.setLastScanTimestamp(nowScan);
            if (component.getWeightKg() == null) {
                component.setWeightKg(15.0 + (bucket % 140) / 10.0);
            }
            if (component.getDestination() == null) {
                component.setDestination(DESTINATIONS.get(bucket % DESTINATIONS.size()));
            }
            component.setCurrentAction("Ready for MANIFEST (" + unit + "/" + component.getTotalUnits() + ")");
        });
        mutations.put(TurnaroundStage.BAGGAGE, (component, unit, nowScan, bucket) -> {
            component.setLastScanTimestamp(nowScan);
            if (component.getUldId() == null) {
                component.setUldId("ULD-" + (600 + (bucket % 12)));
            }
            component.setCurrentAction("Assigned to " + component.getUldId() + " — ready for BAGGAGE");
        });
        mutations.put(TurnaroundStage.LOADSHEET, (component, unit, nowScan, bucket) -> {
            double baseWeight = component.getWeightKg() != null ? component.getWeightKg() : 18.0;
            component.setWeightKg(Math.round((baseWeight + 0.5) * 10.0) / 10.0);
            if (component.getDestination() == null) {
                component.setDestination(DESTINATIONS.get(bucket % DESTINATIONS.size()));
            }
            component.setCurrentAction("Ready for LOADSHEET (" + component.getDestination() + ")");
        });
        mutations.put(TurnaroundStage.DISPATCH, (component, unit, nowScan, bucket) -> {
            component.setLastScanTimestamp(nowScan);
            component.setCurrentAction("Ready for DISPATCH clearance");
        });
        mutations.put(TurnaroundStage.EVENT_BUS, (component, unit, nowScan, bucket) ->
                component.setCurrentAction("Ready for EVENT_BUS publish"));
        mutations.put(TurnaroundStage.PROCESSING, (component, unit, nowScan, bucket) ->
                component.setCurrentAction("Ready for PROCESSING execution"));
        return mutations;
    }

    private final TurnaroundComponentStore repository;
    private final Clock clock;

    public StageTransitionService(TurnaroundComponentStore repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public void advanceFlightTurnaround(String flightNumber, String workerId) {
        List<TurnaroundComponentState> activeItems =
                repository.findByFlightNumberAndStatusNot(flightNumber, ComponentStatus.COMPLETED);

        for (TurnaroundComponentState item : activeItems) {
            advanceSingleComponent(item.getComponentId(), workerId, item.getLeaseEpoch());
        }
    }

    @Transactional
    public TurnaroundComponentState advanceSingleComponent(
            UUID componentId,
            String workerId,
            long expectedEpoch
    ) {
        TurnaroundComponentState component = repository.findById(componentId)
                .orElseThrow(() -> new IllegalArgumentException("Component not found: " + componentId));

        if (component.getLeaseEpoch() != expectedEpoch) {
            return component;
        }

        int totalUnits = Math.max(1, component.getTotalUnits());
        component.setTotalUnits(totalUnits);

        if (component.getLastCompletedUnit() < totalUnits && component.getStatus() != ComponentStatus.COMPLETED) {
            return component;
        }

        Optional<TurnaroundStage> nextStageOpt = component.getStageName().next();
        Instant now = clock.instant();

        if (nextStageOpt.isEmpty()) {
            component.setStatus(ComponentStatus.COMPLETED);
            component.setLastCompletedUnit(totalUnits);
            component.setLeaseOwner(null);
            component.setCurrentAction("Turnaround pipeline complete");
            component.setUpdatedAt(now);
            return repository.save(component);
        }

        TurnaroundStage nextStage = nextStageOpt.get();
        component.setStageName(nextStage);
        component.setLastCompletedUnit(0);
        component.setStatus(ComponentStatus.PENDING);
        component.setLeaseOwner(null);
        applyStageStepMutation(component, nextStage, 0);
        component.setUpdatedAt(now);
        return repository.save(component);
    }

    private void applyStageStepMutation(
            TurnaroundComponentState component,
            TurnaroundStage stage,
            int unit
    ) {
        String nowScan = LocalTime.ofInstant(clock.instant(), clock.getZone()).format(SCAN_FORMAT);
        int bucket = Math.abs(component.getComponentId().hashCode());

        STAGE_STEP_MUTATIONS.getOrDefault(stage, (c, u, s, b) -> { })
                .apply(component, unit, nowScan, bucket);
    }
}