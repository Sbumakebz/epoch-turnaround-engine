package com.turnaround.epoch.engine.application.service;

import com.turnaround.epoch.engine.application.dto.ComponentRow;
import com.turnaround.epoch.engine.application.port.in.ComponentQueryUseCase;
import com.turnaround.epoch.engine.application.port.out.TurnaroundComponentStore;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TurnaroundComponentQueryService implements ComponentQueryUseCase {

    private final TurnaroundComponentStore componentStore;

    public TurnaroundComponentQueryService(TurnaroundComponentStore componentStore) {
        this.componentStore = componentStore;
    }

    @Override
    public List<ComponentRow> findComponentsByFlightNumber(String flightNumber) {
        return componentStore.findByFlightNumber(flightNumber).stream()
                .map(this::toRow)
                .toList();
    }

    private ComponentRow toRow(TurnaroundComponentState state) {
        return new ComponentRow(
                state.getComponentId(),
                state.getFlightNumber(),
                state.getStageName() != null ? state.getStageName().name() : null,
                state.getStageOrder(),
                state.getStatus() != null ? state.getStatus().name() : null,
                state.getLastCompletedUnit(),
                state.getTotalUnits(),
                state.getWeightKg(),
                state.getDestination(),
                state.getUldId(),
                state.getLastScanTimestamp(),
                state.getCurrentAction(),
                state.getLeaseOwner(),
                state.getLeaseEpoch(),
                state.getLeaseExpiresAt(),
                state.getPushbackDeadlineAt(),
                state.getStageDeadlineAt()
        );
    }
}
