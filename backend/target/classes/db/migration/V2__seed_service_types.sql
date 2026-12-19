-- Seed default studio service types for STUDIO 99
INSERT INTO service_types (title, description, default_duration, active_flag)
SELECT 'Individual Portraits', 'Classic studio portrait session for individuals', 60, TRUE
WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE title = 'Individual Portraits');

INSERT INTO service_types (title, description, default_duration, active_flag)
SELECT 'Couple Portraits', 'Editorial studio or outdoor portrait session for couples', 90, TRUE
WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE title = 'Couple Portraits');

INSERT INTO service_types (title, description, default_duration, active_flag)
SELECT 'Group / Family Portraits', 'Multi-person studio portrait session for families and groups', 120, TRUE
WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE title = 'Group / Family Portraits');

INSERT INTO service_types (title, description, default_duration, active_flag)
SELECT 'Fashion Shoots', 'High-fashion editorial and lookbook production', 180, TRUE
WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE title = 'Fashion Shoots');

INSERT INTO service_types (title, description, default_duration, active_flag)
SELECT 'Corporate Portraits', 'Executive headshots and corporate team branding', 120, TRUE
WHERE NOT EXISTS (SELECT 1 FROM service_types WHERE title = 'Corporate Portraits');
