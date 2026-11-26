package com.turnaround.epoch.engine.adapter.out.persistence;

import com.turnaround.epoch.engine.domain.ComponentStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnaroundComponentJpaRepository extends JpaRepository<TurnaroundComponentJpaEntity, UUID> {
    List<TurnaroundComponentJpaEntity> findByFlightNumberOrderByStageOrderAsc(String flightNumber);

    List<TurnaroundComponentJpaEntity> findByFlightNumberAndStatusNot(
            String flightNumber,
            ComponentStatus status
    );
}
