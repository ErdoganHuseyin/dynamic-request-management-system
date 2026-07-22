CREATE TABLE expense_requests (
                                  id BIGINT PRIMARY KEY,
                                  category VARCHAR(30) NOT NULL,
                                  amount DECIMAL(12,2) NOT NULL,
                                  receipt_date DATE NOT NULL,
                                  invoice_number VARCHAR(50) NULL,
                                  description VARCHAR(1000) NULL,
                                  CONSTRAINT fk_expense_requests_id FOREIGN KEY (id) REFERENCES requests(id)
);