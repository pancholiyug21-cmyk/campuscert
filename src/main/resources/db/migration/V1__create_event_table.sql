CREATE TABLE event (
                       id           BIGSERIAL PRIMARY KEY,
                       title        VARCHAR(200) NOT NULL,
                       club_name    VARCHAR(120) NOT NULL,
                       category     VARCHAR(50)  NOT NULL,
                       venue        VARCHAR(200) NOT NULL,
                       start_at     TIMESTAMP    NOT NULL,
                       seat_limit   INTEGER      NOT NULL CHECK (seat_limit > 0),
                       seats_taken  INTEGER      NOT NULL DEFAULT 0 CHECK (seats_taken >= 0),
                       created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
                       CONSTRAINT chk_event_seats CHECK (seats_taken <= seat_limit)
);