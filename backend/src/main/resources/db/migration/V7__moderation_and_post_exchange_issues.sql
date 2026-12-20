ALTER TABLE listing_flags
    ADD COLUMN evidence_public_id VARCHAR(512) NULL,
    ADD COLUMN evidence_resource_type VARCHAR(30) NULL,
    ADD COLUMN reviewed_by_admin_id BIGINT UNSIGNED NULL,
    ADD COLUMN resolution_remarks TEXT NULL,
    ADD COLUMN resolved_at DATETIME NULL,
    ADD CONSTRAINT fk_listing_flags_reviewed_admin
        FOREIGN KEY (reviewed_by_admin_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

CREATE TABLE exchange_issues (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    exchange_id BIGINT UNSIGNED NOT NULL,
    reporter_id BIGINT UNSIGNED NOT NULL,
    issue_type VARCHAR(40) NOT NULL,
    description TEXT NOT NULL,
    evidence_public_id VARCHAR(512) NULL,
    evidence_resource_type VARCHAR(30) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    reviewed_by_admin_id BIGINT UNSIGNED NULL,
    resolution_remarks TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at DATETIME NULL,
    CONSTRAINT fk_exchange_issues_exchange FOREIGN KEY (exchange_id)
        REFERENCES exchanges(id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_exchange_issues_reporter FOREIGN KEY (reporter_id)
        REFERENCES users(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_exchange_issues_admin FOREIGN KEY (reviewed_by_admin_id)
        REFERENCES users(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_exchange_issues_status (status, created_at),
    INDEX idx_exchange_issues_participant (exchange_id, reporter_id, status)
) ENGINE=InnoDB;
