CREATE TABLE app_user (
                          id             BIGSERIAL PRIMARY KEY,
                          full_name      VARCHAR(120) NOT NULL,
                          email          VARCHAR(190) NOT NULL UNIQUE,
                          password_hash  VARCHAR(255) NOT NULL,
                          role           VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
                          enabled        BOOLEAN      NOT NULL DEFAULT TRUE,
                          created_at     TIMESTAMP    NOT NULL DEFAULT NOW(),
                          CONSTRAINT chk_user_role CHECK (role IN ('STUDENT', 'ADMIN'))
);