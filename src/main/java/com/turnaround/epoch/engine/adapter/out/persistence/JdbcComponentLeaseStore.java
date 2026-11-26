package com.turnaround.epoch.engine.adapter.out.persistence;

import com.turnaround.epoch.engine.application.port.out.ComponentLeaseStore;
import com.turnaround.epoch.engine.domain.ComponentStatus;
import com.turnaround.epoch.engine.domain.TurnaroundComponentState;
import com.turnaround.epoch.engine.domain.TurnaroundStage;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcComponentLeaseStore implements ComponentLeaseStore {

    private static final String CLAIM_OR_TAKEOVER_SQL = """
        WITH candidate AS (
            SELECT component_id
            FROM turnaround_components
            WHERE pushback_deadline_at > CAST(:now AS timestamptz)
              AND (
                    status = 'PENDING'
                    OR (status = 'IN_PROGRESS' AND lease_expires_at < CAST(:now AS timestamptz))
                  )
            ORDER BY pushback_deadline_at ASC, stage_order ASC
            LIMIT 1
            FOR UPDATE SKIP LOCKED
        )
        UPDATE turnaround_components tc
        SET status           = 'IN_PROGRESS',
            lease_owner      = :workerId,
            lease_expires_at = CAST(:newLeaseExpiry AS timestamptz),
            lease_epoch      = tc.lease_epoch + 1,
            updated_at       = CAST(:now AS timestamptz)
        FROM candidate
        WHERE tc.component_id = candidate.component_id
        RETURNING tc.*
        """;

    private static final String HEARTBEAT_SQL = """
        UPDATE turnaround_components
        SET lease_expires_at = CAST(:newLeaseExpiry AS timestamptz),
            updated_at       = CAST(:now AS timestamptz)
        WHERE component_id = :componentId
          AND status = 'IN_PROGRESS'
          AND lease_owner = :workerId
          AND lease_epoch = :expectedEpoch
        """;

    private static final String SAVE_CHECKPOINT_FENCED_SQL = """
        UPDATE turnaround_components
        SET checkpoint_payload  = CAST(:checkpointJson AS jsonb),
            last_completed_unit = :completedUnit,
            updated_at          = CAST(:now AS timestamptz)
        WHERE component_id = :componentId
          AND status = 'IN_PROGRESS'
          AND lease_owner = :workerId
          AND lease_epoch = :expectedEpoch
        """;

    private static final RowMapper<TurnaroundComponentState> ROW_MAPPER = (ResultSet rs, int rowNum) -> {
        TurnaroundComponentState state = new TurnaroundComponentState();
        state.setComponentId(rs.getObject("component_id", UUID.class));
        state.setFlightNumber(rs.getString("flight_number"));
        state.setFlightDate(toLocalDate(rs.getDate("flight_date")));
        state.setStageName(TurnaroundStage.valueOf(rs.getString("stage_name")));
        state.setStageOrder(rs.getInt("stage_order"));
        state.setStatus(ComponentStatus.valueOf(rs.getString("status")));
        state.setPushbackDeadlineAt(toInstant(rs.getTimestamp("pushback_deadline_at")));
        state.setStageDeadlineAt(toInstant(rs.getTimestamp("stage_deadline_at")));
        state.setLastCompletedUnit(rs.getInt("last_completed_unit"));
        state.setTotalUnits(rs.getInt("total_units"));
        state.setCheckpointPayload(rs.getString("checkpoint_payload"));
        state.setLeaseOwner(rs.getString("lease_owner"));
        state.setLeaseExpiresAt(toInstant(rs.getTimestamp("lease_expires_at")));
        state.setLeaseEpoch(rs.getLong("lease_epoch"));
        state.setWeightKg(rs.getObject("weight_kg", Double.class));
        state.setDestination(rs.getString("destination"));
        state.setUldId(rs.getString("uld_id"));
        state.setLastScanTimestamp(rs.getString("last_scan_timestamp"));
        state.setCurrentAction(rs.getString("current_action"));
        state.setCreatedAt(toInstant(rs.getTimestamp("created_at")));
        state.setUpdatedAt(toInstant(rs.getTimestamp("updated_at")));
        return state;
    };

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcComponentLeaseStore(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<TurnaroundComponentState> claimOrTakeOver(
            String workerId,
            Instant now,
            Instant newLeaseExpiry) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("workerId", workerId)
                .addValue("now", Timestamp.from(now))
                .addValue("newLeaseExpiry", Timestamp.from(newLeaseExpiry));

        return jdbc.query(CLAIM_OR_TAKEOVER_SQL, params, ROW_MAPPER).stream().findFirst();
    }

    @Override
    public boolean extendLease(
            UUID componentId,
            String workerId,
            long expectedEpoch,
            Instant now,
            Instant newLeaseExpiry) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("componentId", componentId)
                .addValue("workerId", workerId)
                .addValue("expectedEpoch", expectedEpoch)
                .addValue("now", Timestamp.from(now))
                .addValue("newLeaseExpiry", Timestamp.from(newLeaseExpiry));

        return jdbc.update(HEARTBEAT_SQL, params) == 1;
    }

    @Override
    public boolean saveCheckpointFenced(
            UUID componentId,
            String workerId,
            long expectedEpoch,
            int completedUnit,
            String checkpointJson,
            Instant now) {
        if (checkpointJson == null || checkpointJson.isBlank()) {
            throw new IllegalArgumentException("Checkpoint JSON cannot be empty");
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("componentId", componentId)
                .addValue("workerId", workerId)
                .addValue("expectedEpoch", expectedEpoch)
                .addValue("completedUnit", completedUnit)
                .addValue("checkpointJson", checkpointJson)
                .addValue("now", Timestamp.from(now));

        return jdbc.update(SAVE_CHECKPOINT_FENCED_SQL, params) == 1;
    }

    private static Instant toInstant(Timestamp ts) {
        return ts == null ? null : ts.toInstant();
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }
}