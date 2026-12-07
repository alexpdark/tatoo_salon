UPDATE users
SET phone = CASE email
    WHEN 'admin@tattoo.local' THEN '+375290000001'
    WHEN 'client@tattoo.local' THEN '+375290000002'
    WHEN 'master@tattoo.local' THEN '+375290000011'
END
WHERE email IN (
    'admin@tattoo.local',
    'client@tattoo.local',
    'master@tattoo.local'
);

UPDATE masters
SET phone = CASE email
    WHEN 'alexey@tattoo.local' THEN '+375290000011'
    WHEN 'elena@tattoo.local' THEN '+375290000012'
END
WHERE email IN ('alexey@tattoo.local', 'elena@tattoo.local');
