CREATE TABLE saved_item_attachment
(
    id                      VARCHAR(64) PRIMARY KEY,
    item_id                 VARCHAR(64) NOT NULL REFERENCES saved_item (id) ON DELETE CASCADE,
    position                INTEGER     NOT NULL CHECK (position > 0),
    media_type              VARCHAR(20) NOT NULL,
    telegram_file_id        TEXT,
    telegram_file_unique_id TEXT,
    storage_key             TEXT,
    media_group_id          TEXT,
    file_name               TEXT,
    mime_type               TEXT,
    file_size               BIGINT,
    duration_seconds        INTEGER,
    width                   INTEGER,
    height                  INTEGER,

    UNIQUE (item_id, position),
    CHECK (telegram_file_id IS NOT NULL OR storage_key IS NOT NULL)
);