CREATE TABLE IF NOT EXISTS current_section
(
    user_id    BIGINT PRIMARY KEY REFERENCES tg_user (id),
    section_id VARCHAR(64) UNIQUE,
    updated_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TRIGGER update_current_section_updated_at
    BEFORE UPDATE
    ON current_section
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();