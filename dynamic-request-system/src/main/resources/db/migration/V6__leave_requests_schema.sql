CREATE TABLE leave_requests (
                                id BIGINT PRIMARY KEY,
                                leave_type VARCHAR(30) NOT NULL,
                                start_date DATE NOT NULL,
                                end_date DATE NOT NULL,
                                total_days INT NOT NULL,
                                description VARCHAR(1000) NOT NULL,
                                CONSTRAINT fk_leave_requests_id FOREIGN KEY (id) REFERENCES requests(id)
);