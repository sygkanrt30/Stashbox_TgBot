CREATE TABLE telegram_item_message
(
    chat_id    BIGINT NOT NULL,
    message_id INTEGER NOT NULL,
    item_id    VARCHAR(64) NOT NULL REFERENCES item (id) ON DELETE CASCADE,
    PRIMARY KEY (chat_id, message_id)
);

CREATE INDEX idx_telegram_item_message_item_id ON telegram_item_message (item_id);
