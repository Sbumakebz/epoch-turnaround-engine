ALTER TABLE turnaround_components
    ADD COLUMN IF NOT EXISTS current_action      VARCHAR(255),
    ADD COLUMN IF NOT EXISTS weight_kg           DOUBLE PRECISION,
    ADD COLUMN IF NOT EXISTS destination         VARCHAR(32),
    ADD COLUMN IF NOT EXISTS uld_id              VARCHAR(32),
    ADD COLUMN IF NOT EXISTS last_scan_timestamp VARCHAR(32),
    ADD COLUMN IF NOT EXISTS row_version         BIGINT NOT NULL DEFAULT 0;