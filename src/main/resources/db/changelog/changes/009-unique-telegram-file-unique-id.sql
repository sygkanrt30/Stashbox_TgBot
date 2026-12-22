ALTER TABLE item_attachment
    ADD CONSTRAINT unique_telegram_file_unique_id UNIQUE (telegram_file_unique_id);
