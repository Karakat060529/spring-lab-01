
CREATE TABLE app_user (
                          id BIGSERIAL PRIMARY KEY,
                          username VARCHAR(60) NOT NULL UNIQUE,
                          password_hash VARCHAR(100) NOT NULL,
                          enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE user_role (
                           user_id BIGINT NOT NULL REFERENCES app_user(id),
                           role VARCHAR(20) NOT NULL,
                           PRIMARY KEY (user_id, role)
);

-- Insert users with BCrypt hashes
INSERT INTO app_user (username, password_hash)
VALUES
    ('user', '$2a$10$XFNSf6pu.s7IJENH4lA70u/aHHJLDBIEDy4BoI8PlDzkj.twWbkg.'),
    ('admin', '$2a$10$evbd7KAJhpuLNrXs//uzc.bGNfV6Ux54auSdgBwEqcJEUHGsWUUey');

-- Assign USER role to both users
INSERT INTO user_role (user_id, role)
SELECT id, 'USER'
FROM app_user;

-- Assign ADMIN role to admin
INSERT INTO user_role (user_id, role)
SELECT id, 'ADMIN'
FROM app_user
WHERE username = 'admin';
