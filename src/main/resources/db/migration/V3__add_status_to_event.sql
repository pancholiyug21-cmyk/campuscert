ALTER TABLE event
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'published';

ALTER TABLE event
    ADD CONSTRAINT chk_event_status CHECK (status IN ('draft', 'published'));