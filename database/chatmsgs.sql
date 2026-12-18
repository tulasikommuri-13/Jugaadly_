
USE jugaadly;

CREATE TABLE chat_messages (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    request_id BIGINT UNSIGNED NOT NULL,
    sender_id BIGINT UNSIGNED NOT NULL,
    client_message_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    message_text TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    read_at DATETIME(3) NULL,

    CONSTRAINT chk_chat_length
        CHECK (CHAR_LENGTH(TRIM(message_text)) BETWEEN 1 AND 2000),

    CONSTRAINT chk_chat_read
        CHECK (
            (is_read = FALSE AND read_at IS NULL)
            OR (is_read = TRUE AND read_at IS NOT NULL)
        ),

    CONSTRAINT uq_chat_client_message
        UNIQUE (request_id, sender_id, client_message_id),

    CONSTRAINT fk_chat_request
        FOREIGN KEY (request_id)
        REFERENCES exchange_requests(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,

    CONSTRAINT fk_chat_sender
        FOREIGN KEY (sender_id)
        REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,

    INDEX idx_chat_history (request_id, id),
    INDEX idx_chat_unread (request_id, is_read, sender_id)
) ENGINE=InnoDB;


SHOW TABLES;

DESCRIBE chat_messages;
