
-- 1) Şirket
INSERT INTO companies (id, name) VALUES (1, 'Demo A.S.')
    ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 2) Departman (manager_id sonra set edilecek)
INSERT INTO departments (id, name, company_id, manager_id) VALUES (1, 'Yazilim Gelistirme', 1, NULL)
    ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 3) Roller
INSERT INTO roles (id, name) VALUES
                                 (1, 'EMPLOYEE'),
                                 (2, 'MANAGER'),
                                 (3, 'HR_SPECIALIST'),
                                 (4, 'FINANCE_APPROVER'),
                                 (5, 'IT_ADMIN'),
                                 (6, 'COMPANY_ADMIN')
    ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 4) Kullanıcılar
INSERT INTO users (id, first_name, last_name, email, password, department_id, active) VALUES
                                                                                          (1, 'Ali',    'Calisan',   'ali@demo.com',    'x', 1, 1),
                                                                                          (2, 'Muge',   'Yonetici',  'muge@demo.com',   'x', 1, 1),
                                                                                          (3, 'Hasan',  'IK',        'hasan@demo.com',  'x', 1, 1),
                                                                                          (4, 'Figen',  'Finans',    'figen@demo.com',  'x', 1, 1),
                                                                                          (5, 'Ilker',  'IT',        'ilker@demo.com',  'x', 1, 1)
    ON DUPLICATE KEY UPDATE first_name = VALUES(first_name);

-- 5) Departman yöneticisi = Muge
UPDATE departments SET manager_id = 2 WHERE id = 1;

-- 6) Kullanici-Rol eslesmeleri
-- 1: Ali    -> EMPLOYEE
-- 2: Muge   -> EMPLOYEE + MANAGER
-- 3: Hasan  -> HR_SPECIALIST
-- 4: Figen  -> FINANCE_APPROVER
-- 5: Ilker  -> IT_ADMIN
INSERT INTO user_roles (user_id, role_id) VALUES
                                              (1, 1),
                                              (2, 1), (2, 2),
                                              (3, 3),
                                              (4, 4),
                                              (5, 5)
    ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);
