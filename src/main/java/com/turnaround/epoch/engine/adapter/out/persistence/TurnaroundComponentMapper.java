package com.turnaround.epoch.engine.adapter.out.persistence;

import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import org.springframework.stereotype.Component;

@Component
public class TurnaroundComponentMapper {

    public TurnaroundComponentState toDomain(TurnaroundComponentJpaEntity entity) {
        TurnaroundComponentState state = new TurnaroundComponentState();
        state.setComponentId(entity.getComponentId());
        state.setFlightNumber(entity.getFlightNumber());
        state.setFlightDate(entity.getFlightDate());
        state.setStageName(entity.getStageName());
        state.setStageOrder(entity.getStageOrder());
        state.setStatus(entity.getStatus());
        state.setPushbackDeadlineAt(entity.getPushbackDeadlineAt());
        state.setStageDeadlineAt(entity.getStageDeadlineAt());
        state.setLastCompletedUnit(entity.getLastCompletedUnit());
        state.setTotalUnits(entity.getTotalUnits());
        state.setCheckpointPayload(entity.getCheckpointPayload());
        state.setLeaseOwner(entity.getLeaseOwner());
        state.setLeaseExpiresAt(entity.getLeaseExpiresAt());
        state.setLeaseEpoch(entity.getLeaseEpoch());
        state.setWeightKg(entity.getWeightKg());
        state.setDestination(entity.getDestination());
        state.setUldId(entity.getUldId());
        state.setLastScanTimestamp(entity.getLastScanTimestamp());
        state.setCurrentAction(entity.getCurrentAction());
        state.setCreatedAt(entity.getCreatedAt());
        state.setUpdatedAt(entity.getUpdatedAt());
        return state;
    }

    public TurnaroundComponentJpaEntity toEntity(TurnaroundComponentState state) {
        TurnaroundComponentJpaEntity entity = new TurnaroundComponentJpaEntity();
        entity.setComponentId(state.getComponentId());
        entity.setFlightNumber(state.getFlightNumber());
        entity.setFlightDate(state.getFlightDate());
        entity.setStageName(state.getStageName());
        entity.setStageOrder(state.getStageOrder());
        entity.setStatus(state.getStatus());
        entity.setPushbackDeadlineAt(state.getPushbackDeadlineAt());
        entity.setStageDeadlineAt(state.getStageDeadlineAt());
        entity.setLastCompletedUnit(state.getLastCompletedUnit());
        entity.setTotalUnits(state.getTotalUnits());
        entity.setCheckpointPayload(state.getCheckpointPayload());
        entity.setLeaseOwner(state.getLeaseOwner());
        entity.setLeaseExpiresAt(state.getLeaseExpiresAt());
        entity.setLeaseEpoch(state.getLeaseEpoch());
        entity.setWeightKg(state.getWeightKg());
        entity.setDestination(state.getDestination());
        entity.setUldId(state.getUldId());
        entity.setLastScanTimestamp(state.getLastScanTimestamp());
        entity.setCurrentAction(state.getCurrentAction());
        entity.setCreatedAt(state.getCreatedAt());
        entity.setUpdatedAt(state.getUpdatedAt());
        return entity;
    }

    public void copyStateToEntity(TurnaroundComponentState state, TurnaroundComponentJpaEntity entity) {
        entity.setComponentId(state.getComponentId());
        entity.setFlightNumber(state.getFlightNumber());
        entity.setFlightDate(state.getFlightDate());
        entity.setStageName(state.getStageName());
        entity.setStageOrder(state.getStageOrder());
        entity.setStatus(state.getStatus());
        entity.setPushbackDeadlineAt(state.getPushbackDeadlineAt());
        entity.setStageDeadlineAt(state.getStageDeadlineAt());
        entity.setLastCompletedUnit(state.getLastCompletedUnit());
        entity.setTotalUnits(state.getTotalUnits());
        entity.setCheckpointPayload(state.getCheckpointPayload());
        entity.setLeaseOwner(state.getLeaseOwner());
        entity.setLeaseExpiresAt(state.getLeaseExpiresAt());
        entity.setLeaseEpoch(state.getLeaseEpoch());
        entity.setWeightKg(state.getWeightKg());
        entity.setDestination(state.getDestination());
        entity.setUldId(state.getUldId());
        entity.setLastScanTimestamp(state.getLastScanTimestamp());
        entity.setCurrentAction(state.getCurrentAction());
        entity.setCreatedAt(state.getCreatedAt());
        entity.setUpdatedAt(state.getUpdatedAt());
    }
}
