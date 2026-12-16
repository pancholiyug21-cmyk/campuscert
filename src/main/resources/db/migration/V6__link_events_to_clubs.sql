-- 1. New column (empty for now)
ALTER TABLE event ADD COLUMN club_id BIGINT;

-- 2a. Safety net: on a brand-new database there might be no admin yet.
--     Create a disabled "system" admin to own the clubs. It can never log in.
INSERT INTO app_user (full_name, email, password_hash, role, enabled)
SELECT 'CampusCert System', 'system@campuscert.local', 'disabled-account', 'ADMIN', FALSE
    WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE role = 'ADMIN');

-- 2b. Create an approved club for every club name used by events that has no club yet.
--     Coordinator = the first real (enabled) admin.
INSERT INTO club (name, status, coordinator_id, reviewed_at)
SELECT DISTINCT ON (LOWER(e.club_name))
    e.club_name,
    'approved',
    (SELECT id FROM app_user WHERE role = 'ADMIN' ORDER BY enabled DESC, id LIMIT 1),
    NOW()
FROM event e
WHERE NOT EXISTS (SELECT 1 FROM club c WHERE LOWER(c.name) = LOWER(e.club_name))
ORDER BY LOWER(e.club_name), e.club_name;

-- 3. Link every event to its club by name
UPDATE event e
SET club_id = c.id
    FROM club c
WHERE LOWER(c.name) = LOWER(e.club_name);

-- 4. Now every event has a club, so make it required and add the foreign key
ALTER TABLE event ALTER COLUMN club_id SET NOT NULL;
ALTER TABLE event ADD CONSTRAINT fk_event_club FOREIGN KEY (club_id) REFERENCES club(id);
CREATE INDEX idx_event_club ON event (club_id);

-- 5. The old text column is no longer needed
ALTER TABLE event DROP COLUMN club_name;