CREATE TABLE turnaround_components (
                                       component_id         UUID PRIMARY KEY,
                                       flight_number        VARCHAR(16) NOT NULL,
                                       flight_date          DATE NOT NULL,
                                       stage_name           VARCHAR(32) NOT NULL, -- MANIFEST, BAGGAGE, LOADSHEET, DISPATCH, EVENT_BUS, PROCESSING
                                       stage_order          INT NOT NULL,
                                       status               VARCHAR(24) NOT NULL, -- PENDING, IN_PROGRESS, COMPLETED, SLA_BREACHED

    -- Hard deadline propagation
                                       pushback_deadline_at TIMESTAMPTZ NOT NULL,
                                       stage_deadline_at    TIMESTAMPTZ NOT NULL,

    -- Checkpoint cursor & state
                                       last_completed_unit  INT NOT NULL DEFAULT 0,
                                       total_units          INT NOT NULL,
                                       checkpoint_payload   JSONB NOT NULL DEFAULT '{}'::jsonb,

    -- Lease & fencing token
                                       lease_owner          VARCHAR(64),
                                       lease_expires_at     TIMESTAMPTZ,
                                       lease_epoch          BIGINT NOT NULL DEFAULT 0,

                                       created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                       updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Fast lookup for claimable work ordered by tightest deadline first
CREATE INDEX idx_turnaround_claimable
    ON turnaround_components (status, pushback_deadline_at ASC, lease_expires_at);

-- Transactional outbox so stage completion and Kafka publish stay atomic
CREATE TABLE outbox_events (
                               event_id             UUID PRIMARY KEY,
                               aggregate_id         UUID NOT NULL,
                               event_type           VARCHAR(64) NOT NULL,
                               payload              JSONB NOT NULL,
                               published            BOOLEAN NOT NULL DEFAULT FALSE,
                               created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);