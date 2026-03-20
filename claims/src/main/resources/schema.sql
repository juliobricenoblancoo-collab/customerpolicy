CREATE TABLE IF NOT EXISTS claims (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      policy_id BIGINT NOT NULL,
                                      type VARCHAR(50) NOT NULL,
    description VARCHAR(500) NOT NULL,
    incident_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL
    );
