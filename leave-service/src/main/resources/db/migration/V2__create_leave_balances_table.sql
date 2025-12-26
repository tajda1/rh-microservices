CREATE TABLE IF NOT EXISTS leave_balances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    year INT NOT NULL,
    allocated_days INT NOT NULL DEFAULT 25,
    used_days INT NOT NULL DEFAULT 0,
    remaining_days INT,
    conges_payes_used INT DEFAULT 0,
    conge_maladie_used INT DEFAULT 0,
    conge_maternite_used INT DEFAULT 0,
    conge_paternite_used INT DEFAULT 0,
    conge_personnel_used INT DEFAULT 0,
    formation_used INT DEFAULT 0,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    UNIQUE KEY uk_employee_year (employee_id, year),
    INDEX idx_employee_id (employee_id),
    INDEX idx_year (year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
