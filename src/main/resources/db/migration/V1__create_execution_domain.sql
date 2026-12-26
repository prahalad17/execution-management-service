CREATE TABLE action_plan
(
    id                 UUID PRIMARY KEY,
    user_id            UUID        NOT NULL,
    description        TEXT        NOT NULL,
    intention_type     VARCHAR(20) NOT NULL,
    execution_start_at TIMESTAMPTZ NOT NULL,
    execution_end_at   TIMESTAMPTZ NULL,
    status             VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    remarks            TEXT NULL,
    version            BIGINT      NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by         VARCHAR(255),
    updated_by         VARCHAR(255),
    CONSTRAINT uk_action_plan_user_id UNIQUE (user_id, id),
    CONSTRAINT chk_action_plan_description CHECK (length(trim(description)) > 0),
    CONSTRAINT chk_action_plan_intention_type CHECK (intention_type IN ('DO', 'AVOID')),
    CONSTRAINT chk_action_plan_status CHECK (status IN ('ACTIVE', 'COMPLETED', 'MISSED', 'CANCELLED')),
    CONSTRAINT chk_action_plan_window CHECK (execution_end_at IS NULL OR execution_end_at >= execution_start_at)
);

CREATE INDEX idx_action_plan_user_id ON action_plan (user_id);
CREATE INDEX idx_action_plan_user_status ON action_plan (user_id, status);

CREATE TABLE action_entry
(
    id             UUID PRIMARY KEY,
    user_id        UUID        NOT NULL,
    action_plan_id UUID NULL,
    description    TEXT        NOT NULL,
    action_type    VARCHAR(20) NOT NULL,
    occurred_at    TIMESTAMPTZ NOT NULL,
    remarks        TEXT NULL,
    version        BIGINT      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by     VARCHAR(255),
    updated_by     VARCHAR(255),
    CONSTRAINT chk_action_entry_description CHECK (length(trim(description)) > 0),
    CONSTRAINT chk_action_entry_type CHECK (action_type IN ('DID', 'AVOIDED')),
    CONSTRAINT fk_action_entry_plan_owner FOREIGN KEY (user_id, action_plan_id)
        REFERENCES action_plan (user_id, id) ON DELETE SET NULL (action_plan_id)
);

CREATE INDEX idx_action_entry_user_id ON action_entry (user_id);
CREATE INDEX idx_action_entry_user_occurred ON action_entry (user_id, occurred_at);
CREATE INDEX idx_action_entry_action_plan_id ON action_entry (action_plan_id);
