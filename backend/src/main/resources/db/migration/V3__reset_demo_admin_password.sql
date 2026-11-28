UPDATE users
SET password_hash =
        '$2a$10$5RKm2n3KdI/NvqcjJ5wL0.dJAoeThqzjYlzJGi.j63tg272KQITUG',
    first_name = 'Анна',
    last_name = 'Администратор',
    phone = '+79990000001',
    role = 'ADMIN',
    active = TRUE,
    updated_at = CURRENT_TIMESTAMP
WHERE email = 'admin@tattoo.local';
