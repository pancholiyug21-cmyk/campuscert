CREATE TABLE attendance (
                            id               BIGSERIAL PRIMARY KEY,
                            registration_id  BIGINT    NOT NULL UNIQUE REFERENCES registration(id) ON DELETE CASCADE,
                            scanned_by       BIGINT    NOT NULL REFERENCES app_user(id),
                            scanned_at       TIMESTAMP NOT NULL DEFAULT NOW()
);