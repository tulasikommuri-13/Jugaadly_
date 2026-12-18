SET @jugaadly_google_id_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'google_id'
);
SET @jugaadly_google_id_column_ddl = IF(
    @jugaadly_google_id_column_exists = 0,
    'ALTER TABLE users ADD COLUMN google_id VARCHAR(255) NULL',
    'SELECT 1'
);
PREPARE jugaadly_google_id_column_statement FROM @jugaadly_google_id_column_ddl;
EXECUTE jugaadly_google_id_column_statement;
DEALLOCATE PREPARE jugaadly_google_id_column_statement;

SET @jugaadly_google_id_index_exists = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'google_id'
      AND NON_UNIQUE = 0
);
SET @jugaadly_google_id_index_ddl = IF(
    @jugaadly_google_id_index_exists = 0,
    'CREATE UNIQUE INDEX uk_users_google_id ON users (google_id)',
    'SELECT 1'
);
PREPARE jugaadly_google_id_index_statement FROM @jugaadly_google_id_index_ddl;
EXECUTE jugaadly_google_id_index_statement;
DEALLOCATE PREPARE jugaadly_google_id_index_statement;
