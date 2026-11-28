UPDATE masters
SET photo_url = '/images/master-alexey.png',
    updated_at = CURRENT_TIMESTAMP
WHERE email = 'alexey@tattoo.local';

UPDATE masters
SET photo_url = '/images/master-elena.png',
    updated_at = CURRENT_TIMESTAMP
WHERE email = 'elena@tattoo.local';
