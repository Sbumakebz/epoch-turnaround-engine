package com.turnaround.epoch.engine.application.service;

import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UnitStepSimulator {

    private static final Logger log = LoggerFactory.getLogger(UnitStepSimulator.class);
    private static final List<String> DESTINATIONS = List.of("JNB", "CPT", "DUR");
    private static final DateTimeFormatter SCAN_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final List<String> MANIFEST_ACTIONS = List.of(
            "Tag parsed & matched to flight",
            "Passenger & weight verified",
            "Manifest line locked",
            "Manifest verified"
    );
    private static final List<String> BAGGAGE_ACTIONS = List.of(
            "Lease acquired & scanned",
            "Baggage screened",
            "Assigned to ULD",
            "Loaded into ULD"
    );
    private static final List<String> LOADSHEET_ACTIONS = List.of(
            "Aggregating ULD weights",
            "Checking balance & trim",
            "Hold & destination confirmed",
            "Loadsheet balanced"
    );
    private static final List<String> DISPATCH_ACTIONS = List.of(
            "Cross-checking manifest & loadsheet",
            "Verifying ramp & bay clearance",
            "Recording dispatch sign-off",
            "Dispatch cleared"
    );
    private static final List<String> EVENT_BUS_ACTIONS = List.of(
            "Serializing turnaround event",
            "Publishing to turnaround topic",
            "Awaiting consumer acks",
            "Event delivered"
    );
    private static final List<String> PROCESSING_ACTIONS = List.of(
            "Epoch lease acquired for processing",
            "Running stage reconciliation pass",
            "Checkpointing recovery state",
            "Job complete & lease released"
    );

    private static final Map<String, List<String>> STAGE_ACTIONS = Map.of(
            "MANIFEST", MANIFEST_ACTIONS,
            "BAGGAGE", BAGGAGE_ACTIONS,
            "LOADSHEET", LOADSHEET_ACTIONS,
            "DISPATCH", DISPATCH_ACTIONS,
            "EVENT_BUS", EVENT_BUS_ACTIONS,
            "PROCESSING", PROCESSING_ACTIONS
    );

    private final Clock clock;
    private final long fieldDelayMillis;

    public UnitStepSimulator(
            Clock clock,
            @Value("${turnaround.worker.field-delay-ms:200}") long fieldDelayMillis) {
        this.clock = clock;
        this.fieldDelayMillis = fieldDelayMillis;
    }

    public String simulateUnitStep(TurnaroundComponentState component, int unitIndex) {
        int seed = Math.abs(component.getComponentId().hashCode()) + unitIndex;
        double weightKg = Math.round((14.0 + (seed % 180) / 10.0) * 10.0) / 10.0;
        String destination = DESTINATIONS.get(seed % DESTINATIONS.size());
        String uldId = "ULD-" + (600 + (seed % 10));
        String action = actionForStageAndUnit(
                component.getStageName() != null ? component.getStageName().name() : null,
                unitIndex
        );

        List<String> fields = List.of(
                "weightKg",
                "destination",
                "uldId",
                "lastScanTimestamp",
                "currentAction"
        );
        String lastScan = "";

        for (String field : fields) {
            sleepFieldDelay();
            lastScan = LocalTime.ofInstant(clock.instant(), clock.getZone())
                    .format(SCAN_FORMAT);
            log.debug(
                    "Component {} unit {}/{} set {} ({}ms delay)",
                    component.getComponentId(),
                    unitIndex,
                    component.getTotalUnits(),
                    field,
                    fieldDelayMillis
            );
        }

        return String.format(
                "{\"flight\":\"%s\",\"stage\":\"%s\",\"lastUnit\":%d,\"weightKg\":%.1f,\"destination\":\"%s\",\"uldId\":\"%s\",\"lastScanTimestamp\":\"%s\",\"currentAction\":\"%s\"}",
                component.getFlightNumber(),
                component.getStageName() != null ? component.getStageName().name() : "",
                unitIndex,
                weightKg,
                destination,
                uldId,
                lastScan,
                action
        );
    }

    private String actionForStageAndUnit(String stageName, int unitIndex) {
        List<String> stageActions = STAGE_ACTIONS.getOrDefault(
                stageName == null ? "" : stageName.toUpperCase(),
                MANIFEST_ACTIONS
        );
        int idx = Math.floorMod(unitIndex - 1, stageActions.size());
        return stageActions.get(idx);
    }

    private void sleepFieldDelay() {
        if (fieldDelayMillis <= 0) {
            return;
        }
        try {
            Thread.sleep(fieldDelayMillis);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during field simulation", ie);
        }
    }
}
