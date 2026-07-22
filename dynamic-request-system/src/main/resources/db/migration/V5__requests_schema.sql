CREATE TABLE requests (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          request_type VARCHAR(20) NOT NULL,
                          status VARCHAR(30) NOT NULL,
                          requester_id BIGINT NOT NULL,
                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME NULL,
                          submitted_at DATETIME NULL,
                          version BIGINT NULL,
                          CONSTRAINT fk_requests_requester FOREIGN KEY (requester_id) REFERENCES users(id)
);