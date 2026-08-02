CREATE TABLE companies (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           name VARCHAR(150) NOT NULL UNIQUE
);

ALTER TABLE departments
    ADD COLUMN company_id BIGINT;

ALTER TABLE departments
    ADD CONSTRAINT fk_department_company
        FOREIGN KEY (company_id) REFERENCES companies(id);