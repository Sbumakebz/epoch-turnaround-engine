package com.turnaround.epoch.engine.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import com.turnaround.epoch.engine.domain.TurnaroundStage;
import org.junit.jupiter.api.Test;

class TurnaroundComponentTest {

    @Test
    void detectsPushbackDeadlineBreachAtOrAfterDeadline() {
        Instant deadline = Instant.parse("2026-11-23T14:30:00Z");
        Clock beforeClock = Clock.fixed(deadline.minusSeconds(1), ZoneOffset.UTC);
        Clock exactClock = Clock.fixed(deadline, ZoneOffset.UTC);

        TurnaroundComponentState component = sampleComponent(deadline, 50, 180, 1L);

        assertFalse(component.isPushbackBreached(beforeClock));
        assertEquals(Duration.ofSeconds(1), component.timeToPushback(beforeClock));
        assertTrue(component.isPushbackBreached(exactClock));
    }

    private TurnaroundComponentState sampleComponent(
            Instant pushbackDeadline,
            int completedUnits,
            int totalUnits,
            long epoch) {
        TurnaroundComponentState component = new TurnaroundComponentState();
        component.setComponentId(UUID.randomUUID());
        component.setFlightNumber("SA-402");
        component.setStageName(TurnaroundStage.BAGGAGE);
        component.setStageOrder(2);
        component.setStatus(ComponentStatus.IN_PROGRESS);
        component.setPushbackDeadlineAt(pushbackDeadline);
        component.setStageDeadlineAt(pushbackDeadline.minusSeconds(120));
        component.setLastCompletedUnit(completedUnits);
        component.setTotalUnits(totalUnits);
        component.setCheckpointPayload("{}");
        component.setLeaseOwner("worker-A");
        component.setLeaseExpiresAt(pushbackDeadline.minusSeconds(60));
        component.setLeaseEpoch(epoch);
        return component;
    }
}