CREATE TABLE saved_item
(
    id            VARCHAR(64) PRIMARY KEY,
    section_id    VARCHAR(64)  NOT NULL REFERENCES section (id) ON DELETE CASCADE,
    title         VARCHAR(255) NOT NULL DEFAULT '',
    content_type  VARCHAR(16)  NOT NULL,
    body_text     TEXT,
    search_vector TSVECTOR GENERATED ALWAYS AS (
        setweight(to_tsvector('russian', coalesce(title, '')), 'A') ||
        setweight(to_tsvector('english', coalesce(title, '')), 'A') ||
        setweight(to_tsvector('russian', coalesce(body_text, '')), 'B') ||
        setweight(to_tsvector('english', coalesce(body_text, '')), 'B')
        ) STORED,
    payload       JSONB        NOT NULL DEFAULT '{}'::jsonb,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_saved_item_search_fts
    ON saved_item USING GIN (search_vector);
