UPDATE users
SET phone = CASE email
    WHEN 'admin@tattoo.local' THEN '+375291847263'
    WHEN 'client@tattoo.local' THEN '+375336529184'
    WHEN 'master@tattoo.local' THEN '+375445187306'
END
WHERE email IN (
    'admin@tattoo.local',
    'client@tattoo.local',
    'master@tattoo.local'
);

UPDATE masters
SET phone = CASE email
    WHEN 'alexey@tattoo.local' THEN '+375445187306'
    WHEN 'elena@tattoo.local' THEN '+375256830419'
END
WHERE email IN ('alexey@tattoo.local', 'elena@tattoo.local');
