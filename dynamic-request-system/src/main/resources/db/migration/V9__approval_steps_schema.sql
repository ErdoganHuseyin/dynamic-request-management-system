CREATE TABLE approval_steps (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                assigned_approver_id BIGINT NULL,
                                request_id BIGINT NOT NULL,
                                required_role VARCHAR(30) NOT NULL,
                                status VARCHAR(20) NOT NULL,
                                sequence_no INT NOT NULL,
                                comment VARCHAR(1000) NULL,
                                created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                acted_at DATETIME NULL,
                                CONSTRAINT fk_approval_steps_approver FOREIGN KEY (assigned_approver_id) REFERENCES users(id),
                                CONSTRAINT fk_approval_steps_request FOREIGN KEY (request_id) REFERENCES requests(id)
);