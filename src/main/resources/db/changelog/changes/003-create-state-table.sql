CREATE TABLE IF NOT EXISTS action_state
(
    user_id    BIGINT PRIMARY KEY,
    state      VARCHAR(50) NOT NULL DEFAULT 'IDLE',
    updated_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ          DEFAULT now(),
    CONSTRAINT fk_section_user FOREIGN KEY (user_id) REFERENCES tg_user (id)
);

CREATE OR REPLACE FUNCTION update_updated_at_column()
    RETURNS TRIGGER AS
$$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language plpgsql;

CREATE TRIGGER update_action_state_updated_at
    BEFORE UPDATE
    ON action_state
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();