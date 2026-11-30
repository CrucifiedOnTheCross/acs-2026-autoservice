CREATE TABLE change_log (
    event_id VARCHAR(36) PRIMARY KEY,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    operation VARCHAR(10) NOT NULL,
    entity_type VARCHAR(10) NOT NULL,
    entity_id BIGINT NOT NULL,
    details CLOB NOT NULL
);
CREATE INDEX idx_change_log_occurred_at ON change_log(occurred_at);
