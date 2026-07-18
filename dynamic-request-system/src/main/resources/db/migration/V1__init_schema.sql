
CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    manager_id BIGINT NULL
);

CREATE TABLE users(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL ,
    last_name VARCHAR(50) NOT NULL ,
    email VARCHAR(100) NOT NULL  UNIQUE ,
    password VARCHAR(255) NOT NULL ,
    department_id BIGINT NULL,
    active BOOLEAN NOT NULL  DEFAULT TRUE,
    CONSTRAINT fk_users_department FOREIGN KEY (department_id) REFERENCES departments(id)

);

ALTER TABLE departments
    ADD CONSTRAINT fk_departments_manager FOREIGN KEY (manager_id) REFERENCES users(id);

CREATE TABLE roles(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE user_roles(
    user_id BIGINT NOT NULL ,
    role_id BIGINT NOT NULL ,
    PRIMARY KEY (user_id,role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES  roles(id)
);

CREATE TABLE requests(
     id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_type VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    requester_id     BIGINT NOT NULL ,
    created_at DATETIME NOT NULL  DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL,
    submitted_at DATETIME NULL,
    version BIGINT NULL,
    CONSTRAINT fk_requests_requester FOREIGN KEY (requester_id) REFERENCES users(id)
);


CREATE TABLE leave_requests(
    id BIGINT  PRIMARY KEY,
    leave_type VARCHAR(30) NOT NULL ,
    start_date DATE NOT NULL ,
    end_date DATE NOT NULL,
    total_days INT NOT NULL,
    description VARCHAR(1000) NOT NULL ,
    CONSTRAINT fk_leave_requests_id FOREIGN KEY (id) REFERENCES requests(id)
);


CREATE TABLE expense_requests(
    id BIGINT  PRIMARY KEY,
    category VARCHAR(30) NOT NULL ,
    amount DECIMAL(12,2) NOT NULL ,
    receipt_date DATE NOT NULL ,
    invoice_number VARCHAR(50) NULL,
    description VARCHAR(1000) NULL,
    CONSTRAINT fk_expense_requests_id FOREIGN KEY (id) REFERENCES requests(id)
);

CREATE TABLE equipment_requests(
    id BIGINT  PRIMARY KEY,
    item_type VARCHAR(30) NOT NULL ,
    cost_category VARCHAR(10) NOT NULL ,
    reason VARCHAR(500) NOT NULL ,
    CONSTRAINT fk_equipment_requests_id FOREIGN KEY (id) REFERENCES requests(id)
);


CREATE TABLE approval_steps(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    assigned_approver_id BIGINT NULL,
    request_id BIGINT NOT NULL ,
    required_role VARCHAR(30) NOT NULL ,
    status VARCHAR(20) NOT NULL ,
    sequence_no INT NOT NULL ,
    comment VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    acted_at DATETIME NULL,
    CONSTRAINT fk_approval_steps_approver FOREIGN KEY (assigned_approver_id) REFERENCES users(id),
    CONSTRAINT fk_approval_steps_request FOREIGN KEY (request_id) REFERENCES  requests(id)
);