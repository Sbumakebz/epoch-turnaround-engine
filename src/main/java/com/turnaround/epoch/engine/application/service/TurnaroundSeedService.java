package com.turnaround.epoch.engine.application.service;

import com.turnaround.epoch.engine.application.dto.SeedTurnaroundRequest;
import com.turnaround.epoch.engine.application.dto.SeedTurnaroundResponse;
import com.turnaround.epoch.engine.application.dto.SeededStage;
import com.turnaround.epoch.engine.application.port.in.SeedTurnaroundUseCase;
import com.turnaround.epoch.engine.application.port.out.TurnaroundComponentStore;
import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import com.turnaround.epoch.engine.domain.TurnaroundStage;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TurnaroundSeedService implements SeedTurnaroundUseCase {

    private static final int MANIFEST_UNITS = 20;
    private static final double MANIFEST_DEADLINE_FRACTION = 0.40;
    private static final double BAGGAGE_DEADLINE_FRACTION = 0.75;
    private static final long LOADSHEET_DEADLINE_BACKOFF_SECONDS = 10;
    private static final int DEFAULT_STAGE_UNITS = 10;

    private final TurnaroundComponentStore componentStore;
    private final Clock clock;

    public TurnaroundSeedService(TurnaroundComponentStore componentStore, Clock clock) {
        this.componentStore = componentStore;
        this.clock = clock;
    }

    @Override
    @Transactional
    public SeedTurnaroundResponse seedTurnaround(SeedTurnaroundRequest request) {
        Instant now = clock.instant();
        Instant pushbackDeadlineAt = now.plusSeconds(request.pushbackInSeconds());

        List<TurnaroundStage> seedStages = List.of(
                TurnaroundStage.MANIFEST,
                TurnaroundStage.BAGGAGE,
                TurnaroundStage.LOADSHEET
        );

        List<SeededStage> seededStages = new ArrayList<>();
        for (TurnaroundStage stage : seedStages) {
            UUID componentId = UUID.randomUUID();
            int totalUnits = unitsFor(stage, request);
            Instant stageDeadlineAt = deadlineFor(stage, request, now, pushbackDeadlineAt);

            TurnaroundComponentState component = new TurnaroundComponentState();
            component.setComponentId(componentId);
            component.setFlightNumber(request.flightNumber());
            component.setFlightDate(now.atZone(clock.getZone()).toLocalDate());
            component.setStageName(stage);
            component.setStageOrder(stage.ordinal() + 1);
            component.setStatus(ComponentStatus.PENDING);
            component.setPushbackDeadlineAt(pushbackDeadlineAt);
            component.setStageDeadlineAt(stageDeadlineAt);
            component.setLastCompletedUnit(0);
            component.setTotalUnits(totalUnits);
            component.setCheckpointPayload("{}");
            component.setLeaseEpoch(0);
            component.setCreatedAt(now);
            component.setUpdatedAt(now);
            componentStore.save(component);

            seededStages.add(new SeededStage(
                    componentId,
                    stage.name(),
                    stage.ordinal() + 1,
                    ComponentStatus.PENDING.name(),
                    totalUnits,
                    stageDeadlineAt));
        }

        return new SeedTurnaroundResponse(
                request.flightNumber(),
                pushbackDeadlineAt,
                seededStages
        );
    }

    private int unitsFor(TurnaroundStage stage, SeedTurnaroundRequest request) {
        return switch (stage) {
            case MANIFEST -> MANIFEST_UNITS;
            case BAGGAGE -> request.baggageUnits();
            case LOADSHEET -> request.loadsheetUnits();
            default -> DEFAULT_STAGE_UNITS;
        };
    }

    private Instant deadlineFor(
            TurnaroundStage stage,
            SeedTurnaroundRequest request,
            Instant now,
            Instant pushbackDeadlineAt
    ) {
        return switch (stage) {
            case MANIFEST -> now.plus(Duration.ofSeconds((long) (request.pushbackInSeconds() * MANIFEST_DEADLINE_FRACTION)));
            case BAGGAGE -> now.plus(Duration.ofSeconds((long) (request.pushbackInSeconds() * BAGGAGE_DEADLINE_FRACTION)));
            case LOADSHEET -> pushbackDeadlineAt.minusSeconds(LOADSHEET_DEADLINE_BACKOFF_SECONDS);
            default -> pushbackDeadlineAt;
        };
    }
}
