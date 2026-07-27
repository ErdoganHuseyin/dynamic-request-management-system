CREATE TABLE equipment_requests (
                                    id BIGINT PRIMARY KEY,
                                    item_type VARCHAR(30) NOT NULL,
                                    cost_category VARCHAR(10) NOT NULL,
                                    reason VARCHAR(500) NOT NULL,
                                    CONSTRAINT fk_equipment_requests_id FOREIGN KEY (id) REFERENCES requests(id)
);