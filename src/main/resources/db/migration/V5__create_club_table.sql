CREATE TABLE club (
                      id              BIGSERIAL PRIMARY KEY,
                      name            VARCHAR(120)  NOT NULL,
                      description     VARCHAR(1000),
                      status          VARCHAR(20)   NOT NULL DEFAULT 'pending',
                      coordinator_id  BIGINT        NOT NULL REFERENCES app_user(id),
                      created_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
                      reviewed_at     TIMESTAMP,
                      CONSTRAINT chk_club_status CHECK (status IN ('pending', 'approved', 'rejected'))
);

-- "Robotics Club" and "robotics club" count as the same name
CREATE UNIQUE INDEX ux_club_name_lower ON club (LOWER(name));

-- Makes "find clubs by coordinator" fast
CREATE INDEX idx_club_coordinator ON club (coordinator_id);