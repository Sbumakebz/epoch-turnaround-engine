package com.turnaround.epoch.engine.adapter.out.persistence;

import com.turnaround.epoch.engine.application.port.out.TurnaroundComponentStore;
import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class JpaTurnaroundComponentStore implements TurnaroundComponentStore {

    private final TurnaroundComponentJpaRepository jpaRepository;
    private final TurnaroundComponentMapper mapper;

    public JpaTurnaroundComponentStore(
            TurnaroundComponentJpaRepository jpaRepository,
            TurnaroundComponentMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TurnaroundComponentState> findById(UUID componentId) {
        return jpaRepository.findById(componentId).map(mapper::toDomain);
    }

    @Override
    public TurnaroundComponentState save(TurnaroundComponentState component) {
        TurnaroundComponentJpaEntity entity = jpaRepository.findById(component.getComponentId())
                .orElseGet(TurnaroundComponentJpaEntity::new);
        mapper.copyStateToEntity(component, entity);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<TurnaroundComponentState> findByFlightNumberAndStatusNot(
            String flightNumber,
            ComponentStatus status
    ) {
        return jpaRepository.findByFlightNumberAndStatusNot(flightNumber, status).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<TurnaroundComponentState> findByFlightNumber(String flightNumber) {
        return jpaRepository.findByFlightNumberOrderByStageOrderAsc(flightNumber).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
