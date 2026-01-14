-- Approval Template: defines the workflow
CREATE TABLE IF NOT EXISTS approval_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    request_type VARCHAR(50) NOT NULL,
    total_stages INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Approval Stage: each step in the workflow
CREATE TABLE IF NOT EXISTS approval_stage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_id BIGINT NOT NULL,
    stage_order INT NOT NULL,
    approver_role VARCHAR(50) NOT NULL,
    FOREIGN KEY (template_id) REFERENCES approval_template(id) ON DELETE CASCADE
);

-- Approval Request: actual request submitted by user
CREATE TABLE IF NOT EXISTS approval_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_id BIGINT NOT NULL,
    requester_id VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    current_stage INT NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (template_id) REFERENCES approval_template(id)
);

-- Approval Action: log of approve/reject actions
CREATE TABLE IF NOT EXISTS approval_action (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    stage_order INT NOT NULL,
    approver_id VARCHAR(50) NOT NULL,
    action VARCHAR(20) NOT NULL,
    comment TEXT,
    acted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES approval_request(id) ON DELETE CASCADE
);

-- Sample data
INSERT IGNORE INTO approval_template (id, name, request_type, total_stages) VALUES
(1, 'Equipment Usage Request', 'EQUIPMENT_USAGE', 2),
(2, 'User Registration', 'USER_REGISTRATION', 3);

INSERT IGNORE INTO approval_stage (template_id, stage_order, approver_role) VALUES
(1, 1, 'TEAM_LEADER'),
(1, 2, 'DEPARTMENT_HEAD'),
(2, 1, 'TEAM_LEADER'),
(2, 2, 'DEPARTMENT_HEAD'),
(2, 3, 'ADMIN');
