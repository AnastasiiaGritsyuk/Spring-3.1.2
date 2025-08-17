INSERT INTO roles (name)
SELECT 'ROLE_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_ADMIN');

INSERT INTO roles (name)
SELECT 'ROLE_USER'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_USER');

-- Вставляем администратора (если не существует)
INSERT INTO users (username, password, name, age, email)
SELECT
    'admin',
    '$2a$10$JaOuMPWh7tyICyOFPY0rYeTn2P64Dp4PEzmzJCThwTZbYeSWKeBoC',
    'Admin',
    30,
    'admin@example.com'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- Связываем администратора с ролью (если связь не существует)
INSERT INTO users_roles (user_id, role_id)
SELECT
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM roles WHERE name = 'ROLE_ADMIN')
WHERE NOT EXISTS (
    SELECT 1 FROM users_roles
    WHERE user_id = (SELECT id FROM users WHERE username = 'admin')
      AND role_id = (SELECT id FROM roles WHERE name = 'ROLE_ADMIN')
);