package com.turnaround.epoch.engine.adapter.out.persistence;

import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundStage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "turnaround_components")
@Getter
@Setter
public class TurnaroundComponentJpaEntity {

    @Id
    @Column(name = "component_id", nullable = false, updatable = false)
    private UUID componentId;

    @Column(name = "flight_number", nullable = false)
    private String flightNumber;

    @Column(name = "flight_date", nullable = false)
    private LocalDate flightDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage_name", nullable = false)
    private TurnaroundStage stageName;

    @Column(name = "stage_order", nullable = false)
    private int stageOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ComponentStatus status;

    @Column(name = "pushback_deadline_at", nullable = false)
    private Instant pushbackDeadlineAt;

    @Column(name = "stage_deadline_at", nullable = false)
    private Instant stageDeadlineAt;

    @Column(name = "last_completed_unit", nullable = false)
    private int lastCompletedUnit;

    @Column(name = "total_units", nullable = false)
    private int totalUnits;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "checkpoint_payload", nullable = false, columnDefinition = "jsonb")
    private String checkpointPayload;

    @Column(name = "lease_owner")
    private String leaseOwner;

    @Column(name = "lease_expires_at")
    private Instant leaseExpiresAt;

    @Column(name = "lease_epoch", nullable = false)
    private long leaseEpoch;

    @Column(name = "weight_kg")
    private Double weightKg;

    @Column(name = "destination")
    private String destination;

    @Column(name = "uld_id")
    private String uldId;

    @Column(name = "last_scan_timestamp")
    private String lastScanTimestamp;

    @Column(name = "current_action")
    private String currentAction;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;
}
