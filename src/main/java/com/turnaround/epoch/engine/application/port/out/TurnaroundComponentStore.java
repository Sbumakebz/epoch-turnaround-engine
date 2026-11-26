package com.turnaround.epoch.engine.application.port.out;

import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TurnaroundComponentStore {

    Optional<TurnaroundComponentState> findById(UUID componentId);

    TurnaroundComponentState save(TurnaroundComponentState component);

    List<TurnaroundComponentState> findByFlightNumberAndStatusNot(
            String flightNumber,
            ComponentStatus status
    );

    List<TurnaroundComponentState> findByFlightNumber(String flightNumber);
}
