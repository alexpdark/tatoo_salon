UPDATE services
SET price = CASE name
    WHEN 'Маленькая татуировка' THEN 90.00
    WHEN 'Средняя татуировка' THEN 250.00
    WHEN 'Большая татуировка' THEN 550.00
    WHEN 'Перекрытие старой татуировки' THEN 320.00
    WHEN 'Разработка индивидуального эскиза' THEN 70.00
    ELSE price
END,
updated_at = CURRENT_TIMESTAMP;

UPDATE appointments a
SET price = s.price
FROM services s
WHERE s.id = a.service_id;

UPDATE payments
SET currency = 'BYN';

DELETE FROM master_portfolio
WHERE image_url LIKE 'https://placehold.co/%';

INSERT INTO master_portfolio (master_id, image_url, title, description, position)
SELECT id, '/images/portfolio/sketch-skull-rose.png',
       'Череп и роза', 'Контрастный эскиз в dark art стиле', 1
FROM masters WHERE email = 'alexey@tattoo.local'
ON CONFLICT DO NOTHING;

INSERT INTO master_portfolio (master_id, image_url, title, description, position)
SELECT id, '/images/portfolio/sketch-warrior-girl.png',
       'Воительница', 'Детализированная dark-fantasy композиция', 2
FROM masters WHERE email = 'alexey@tattoo.local'
ON CONFLICT DO NOTHING;

INSERT INTO master_portfolio (master_id, image_url, title, description, position)
SELECT id, '/images/portfolio/sketch-samurai.png',
       'Самурай', 'Авторский эскиз с восточной символикой', 3
FROM masters WHERE email = 'alexey@tattoo.local'
ON CONFLICT DO NOTHING;

INSERT INTO master_portfolio (master_id, image_url, title, description, position)
SELECT id, '/images/portfolio/sketch-japan.png',
       'Пагода на рукав', 'Вертикальная японская композиция', 1
FROM masters WHERE email = 'elena@tattoo.local'
ON CONFLICT DO NOTHING;

INSERT INTO master_portfolio (master_id, image_url, title, description, position)
SELECT id, '/images/portfolio/sketch-temple.png',
       'Храм и сакура', 'Японский пейзаж в чёрно-красной палитре', 2
FROM masters WHERE email = 'elena@tattoo.local'
ON CONFLICT DO NOTHING;

INSERT INTO master_portfolio (master_id, image_url, title, description, position)
SELECT id, '/images/portfolio/sketch-butterfly.png',
       'Бабочка и цветы', 'Нежный эскиз с цветочной растяжкой', 3
FROM masters WHERE email = 'elena@tattoo.local'
ON CONFLICT DO NOTHING;
