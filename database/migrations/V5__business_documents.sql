CREATE TABLE IF NOT EXISTS business_documents (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    business_profile_id BIGINT UNSIGNED NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    public_id VARCHAR(512) NOT NULL,
    resource_type VARCHAR(20) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_business_document_profile
        FOREIGN KEY (business_profile_id)
        REFERENCES business_profiles(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_business_document_profile (business_profile_id)
) ENGINE=InnoDB;
