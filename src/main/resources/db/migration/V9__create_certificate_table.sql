CREATE TABLE certificate (
                             id               BIGSERIAL PRIMARY KEY,
                             code             VARCHAR(20)  NOT NULL UNIQUE,
                             registration_id  BIGINT       NOT NULL UNIQUE REFERENCES registration(id),

    -- Snapshots: copied at issue time, never change afterwards
                             recipient_name   VARCHAR(120) NOT NULL,
                             event_title      VARCHAR(200) NOT NULL,
                             club_name        VARCHAR(120) NOT NULL,
                             event_date       DATE         NOT NULL,

                             issued_at        TIMESTAMP    NOT NULL DEFAULT NOW(),
                             revoked          BOOLEAN      NOT NULL DEFAULT FALSE,
                             revoked_reason   VARCHAR(255)
);