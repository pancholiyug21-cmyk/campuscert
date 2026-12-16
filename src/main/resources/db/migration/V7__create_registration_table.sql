CREATE TABLE registration (
                              id             BIGSERIAL PRIMARY KEY,
                              event_id       BIGINT      NOT NULL REFERENCES event(id) ON DELETE CASCADE,
                              user_id        BIGINT      NOT NULL REFERENCES app_user(id),
                              qr_token       VARCHAR(64) NOT NULL UNIQUE,
                              registered_at  TIMESTAMP   NOT NULL DEFAULT NOW(),
                              CONSTRAINT ux_registration_event_user UNIQUE (event_id, user_id)
);

CREATE INDEX idx_registration_user ON registration (user_id);

-- The seats_taken numbers in our sample events were made up (no real registrations exist).
-- From now on, seats_taken counts real registrations, so start everyone at 0.
UPDATE event SET seats_taken = 0;