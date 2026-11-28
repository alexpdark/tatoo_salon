INSERT INTO users (
    email, password_hash, first_name, last_name, phone, role, active
) VALUES
    (
        'admin@tattoo.local',
        '$2a$10$5RKm2n3KdI/NvqcjJ5wL0.dJAoeThqzjYlzJGi.j63tg272KQITUG',
        'Анна',
        'Администратор',
        '+79990000001',
        'ADMIN',
        TRUE
    ),
    (
        'client@tattoo.local',
        '$2a$10$Z40vWBoP9pmyridLb2.NPe9u6W8aF27dp3/IWcqAgRQw2NLsTqzja',
        'Мария',
        'Клиентова',
        '+79990000002',
        'USER',
        TRUE
    )
ON CONFLICT (email) DO NOTHING;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_masters_email'
          AND conrelid = 'masters'::regclass
    ) THEN
        ALTER TABLE masters
            ADD CONSTRAINT uk_masters_email UNIQUE (email);
    END IF;
END
$$;

INSERT INTO masters (
    first_name, last_name, description, specialization,
    experience_years, photo_url, phone, email, active
) VALUES
    (
        'Алексей',
        'Черный',
        'Специалист по графике, blackwork и крупным чёрно-серым работам.',
        'Blackwork / графика',
        8,
        NULL,
        '+79990000011',
        'alexey@tattoo.local',
        TRUE
    ),
    (
        'Елена',
        'Искра',
        'Мастер цветных татуировок, ботанических мотивов и delicate-line.',
        'Color / delicate line',
        6,
        NULL,
        '+79990000012',
        'elena@tattoo.local',
        TRUE
    )
ON CONFLICT (email) DO NOTHING;

INSERT INTO master_portfolio (
    master_id, image_url, title, description, position
)
SELECT id, 'https://placehold.co/800x800/111111/ffffff/png',
       'Blackwork эскиз', 'Геометрия и чёрная графика', 1
FROM masters WHERE email = 'alexey@tattoo.local';

INSERT INTO master_portfolio (
    master_id, image_url, title, description, position
)
SELECT id, 'https://placehold.co/800x800/222222/ffffff/png',
       'Цветная работа', 'Ботаника и мягкая цветовая палитра', 1
FROM masters WHERE email = 'elena@tattoo.local';

INSERT INTO services (
    name, description, price, duration_minutes, image_url, active
) VALUES
    (
        'Маленькая татуировка',
        'Минималистичная работа малого размера по готовому эскизу.',
        3000.00,
        60,
        NULL,
        TRUE
    ),
    (
        'Средняя татуировка',
        'Композиция среднего размера с разработкой эскиза.',
        7000.00,
        120,
        NULL,
        TRUE
    ),
    (
        'Большая татуировка',
        'Крупная работа с детальной проработкой и несколькими сеансами.',
        15000.00,
        240,
        NULL,
        TRUE
    ),
    (
        'Перекрытие старой татуировки',
        'Корректирующая работа с подбором композиции и цветовой гаммы.',
        9000.00,
        180,
        NULL,
        TRUE
    ),
    (
        'Разработка индивидуального эскиза',
        'Консультация и создание авторской идеи с учётом пожеланий клиента.',
        2500.00,
        90,
        NULL,
        TRUE
    )
ON CONFLICT (name) DO NOTHING;

INSERT INTO schedules (
    master_id, day_of_week, start_time, end_time, active
)
SELECT id, day_of_week, start_time, end_time, TRUE
FROM masters
CROSS JOIN (
    VALUES
        (1, TIME '10:00', TIME '18:00'),
        (2, TIME '10:00', TIME '18:00'),
        (3, TIME '10:00', TIME '18:00'),
        (4, TIME '11:00', TIME '19:00'),
        (5, TIME '11:00', TIME '19:00')
) AS days(day_of_week, start_time, end_time)
WHERE masters.email IN ('alexey@tattoo.local', 'elena@tattoo.local')
ON CONFLICT (master_id, day_of_week) DO NOTHING;
