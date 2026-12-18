-- Chat persistence required by ChatMessage. Existing requests and users stay intact.
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT UNSIGNED NOT NULL,
    sender_id BIGINT UNSIGNED NOT NULL,
    client_message_id CHAR(36) NOT NULL,
    message_text TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at DATETIME NULL,
    CONSTRAINT uq_chat_request_sender_client UNIQUE
        (request_id, sender_id, client_message_id),
    CONSTRAINT fk_chat_message_request FOREIGN KEY (request_id)
        REFERENCES exchange_requests(id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_chat_message_sender FOREIGN KEY (sender_id)
        REFERENCES users(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_chat_request_id (request_id, id),
    INDEX idx_chat_sender_created (sender_id, created_at)
) ENGINE=InnoDB;

-- public_id is NULL for previously uploaded images because their Cloudinary
-- deletion identifier was not persisted. New uploads can be safely deleted.
SET @jugaadly_public_id_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'listing_images'
      AND COLUMN_NAME = 'public_id'
);
SET @jugaadly_public_id_ddl = IF(
    @jugaadly_public_id_exists = 0,
    'ALTER TABLE listing_images ADD COLUMN public_id VARCHAR(255) NULL AFTER file_url',
    'SELECT 1'
);
PREPARE jugaadly_public_id_statement FROM @jugaadly_public_id_ddl;
EXECUTE jugaadly_public_id_statement;
DEALLOCATE PREPARE jugaadly_public_id_statement;

-- Historical buyer/supplier account labels map to the single USER role model.
UPDATE users SET role = 'USER'
WHERE UPPER(role) IN ('BUYER', 'SUPPLIER');

-- Normalize legacy values used by the new EnumType.STRING mappings.
UPDATE listing_flags
SET status = CASE WHEN LOWER(status) = 'reviewed' THEN 'UNDER_REVIEW'
                  ELSE UPPER(status) END
WHERE BINARY status <> BINARY UPPER(status)
   OR LOWER(status) = 'reviewed';

UPDATE moderation_actions
SET action_type = CASE WHEN LOWER(action_type) = 'warning'
                       THEN 'CORRECTION_REQUESTED'
                       ELSE UPPER(action_type) END
WHERE BINARY action_type <> BINARY UPPER(action_type)
   OR LOWER(action_type) = 'warning';

UPDATE dispute_resolutions
SET resolution_type = CASE
    WHEN LOWER(resolution_type) = 'quantity_adjustment'
        THEN 'QUANTITY_ADJUSTED'
    ELSE UPPER(resolution_type)
END
WHERE BINARY resolution_type <> BINARY UPPER(resolution_type)
   OR LOWER(resolution_type) = 'quantity_adjustment';
