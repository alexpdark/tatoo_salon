ALTER TABLE users DROP CONSTRAINT IF EXISTS chk_users_role;
ALTER TABLE users
    ADD CONSTRAINT chk_users_role
    CHECK (role IN ('USER', 'ADMIN', 'TATTOO_MASTER'));

ALTER TABLE masters ADD COLUMN IF NOT EXISTS user_id BIGINT;
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_masters_user'
          AND conrelid = 'masters'::regclass
    ) THEN
        ALTER TABLE masters
            ADD CONSTRAINT fk_masters_user
            FOREIGN KEY (user_id) REFERENCES users(id);
    END IF;
END
$$;
CREATE UNIQUE INDEX IF NOT EXISTS uk_masters_user ON masters(user_id)
    WHERE user_id IS NOT NULL;

CREATE TABLE IF NOT EXISTS master_reviews (
    id BIGSERIAL PRIMARY KEY,
    master_id BIGINT NOT NULL REFERENCES masters(id) ON DELETE CASCADE,
    client_name VARCHAR(150) NOT NULL,
    rating SMALLINT NOT NULL,
    comment TEXT NOT NULL,
    work_image_url VARCHAR(1024),
    approved BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_master_review_rating CHECK (rating BETWEEN 1 AND 5)
);

CREATE INDEX IF NOT EXISTS idx_master_reviews_master
    ON master_reviews(master_id, created_at DESC);

INSERT INTO users (
    email, password_hash, first_name, last_name, phone, role, active
) VALUES (
    'master@tattoo.local',
    '$2a$10$TORVdl8mmTPOYIYHH4fbd.8ucg8kcQNvv1JWdQo6Btxe.ivxtPydS',
    'Алексей',
    'Черный',
    '+79990000011',
    'TATTOO_MASTER',
    TRUE
) ON CONFLICT (email) DO UPDATE
SET role = 'TATTOO_MASTER',
    password_hash = EXCLUDED.password_hash,
    active = TRUE;

UPDATE masters
SET user_id = (SELECT id FROM users WHERE email = 'master@tattoo.local')
WHERE email = 'alexey@tattoo.local';

INSERT INTO master_reviews (
    master_id, client_name, rating, comment, work_image_url, approved
)
SELECT id,
       'Ольга С.',
       5,
       'Алексей аккуратно рассказал про подготовку и сделал идеальный blackwork-эскиз. Больно почти не чувствовала, а заживление прошло отлично.',
       'https://placehold.co/800x800/171717/eaeaea/png?text=Blackwork',
       TRUE
FROM masters
WHERE email = 'alexey@tattoo.local';

INSERT INTO master_reviews (
    master_id, client_name, rating, comment, work_image_url, approved
)
SELECT id,
       'Дмитрий К.',
       5,
       'Делал перекрытие, результат превзошёл ожидания. Мастер учитывал форму руки и предложил лучшее решение.',
       'https://placehold.co/800x800/242424/f5f5f5/png?text=Cover-up',
       TRUE
FROM masters
WHERE email = 'alexey@tattoo.local';

INSERT INTO master_reviews (
    master_id, client_name, rating, comment, work_image_url, approved
)
SELECT id,
       'Марина В.',
       5,
       'Елена создала нежный ботанический дизайн. Запись была удобной, а результат получился очень естественным.',
       'https://placehold.co/800x800/303030/f5f5f5/png?text=Botanical',
       TRUE
FROM masters
WHERE email = 'elena@tattoo.local';

INSERT INTO appointments (
    user_id, master_id, service_id, start_at, end_at,
    price, status, comment
)
SELECT client.id,
       master.id,
       service.id,
       CURRENT_DATE + INTERVAL '3 days' + TIME '12:00',
       CURRENT_DATE + INTERVAL '3 days' + TIME '14:00',
       service.price,
       'CONFIRMED',
       'Тестовая запись мастеру Алексею'
FROM users client
CROSS JOIN masters master
CROSS JOIN services service
WHERE client.email = 'client@tattoo.local'
  AND master.email = 'alexey@tattoo.local'
  AND service.name = 'Средняя татуировка'
  AND NOT EXISTS (
      SELECT 1 FROM appointments a
      WHERE a.user_id = client.id
        AND a.master_id = master.id
        AND a.comment = 'Тестовая запись мастеру Алексею'
  );

INSERT INTO appointments (
    user_id, master_id, service_id, start_at, end_at,
    price, status, comment
)
SELECT client.id,
       master.id,
       service.id,
       CURRENT_DATE - INTERVAL '14 days' + TIME '14:00',
       CURRENT_DATE - INTERVAL '14 days' + TIME '15:00',
       service.price,
       'COMPLETED',
       'Завершённая демонстрационная работа'
FROM users client
CROSS JOIN masters master
CROSS JOIN services service
WHERE client.email = 'client@tattoo.local'
  AND master.email = 'alexey@tattoo.local'
  AND service.name = 'Маленькая татуировка'
  AND NOT EXISTS (
      SELECT 1 FROM appointments a
      WHERE a.user_id = client.id
        AND a.master_id = master.id
        AND a.comment = 'Завершённая демонстрационная работа'
  );
