CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(32) UNIQUE,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE INDEX idx_users_name ON users (first_name, last_name);
CREATE INDEX idx_users_phone ON users (phone);

CREATE TABLE masters (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    description TEXT,
    specialization VARCHAR(255),
    experience_years INTEGER,
    photo_url VARCHAR(1024),
    phone VARCHAR(32),
    email VARCHAR(254),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_master_experience CHECK (experience_years IS NULL OR experience_years >= 0)
);

CREATE TABLE services (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    price NUMERIC(12, 2) NOT NULL,
    duration_minutes INTEGER NOT NULL,
    image_url VARCHAR(1024),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_service_price CHECK (price >= 0),
    CONSTRAINT chk_service_duration CHECK (duration_minutes > 0)
);

CREATE TABLE master_portfolio (
    id BIGSERIAL PRIMARY KEY,
    master_id BIGINT NOT NULL REFERENCES masters(id),
    image_url VARCHAR(1024) NOT NULL,
    title VARCHAR(255),
    description TEXT,
    position INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT chk_portfolio_position CHECK (position >= 0)
);

CREATE INDEX idx_portfolio_master_position ON master_portfolio (master_id, position);

CREATE TABLE schedules (
    id BIGSERIAL PRIMARY KEY,
    master_id BIGINT NOT NULL REFERENCES masters(id),
    day_of_week SMALLINT NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_schedule_day CHECK (day_of_week BETWEEN 1 AND 7),
    CONSTRAINT chk_schedule_time CHECK (start_time < end_time),
    CONSTRAINT uk_schedule_master_day UNIQUE (master_id, day_of_week)
);

CREATE INDEX idx_schedules_master_day ON schedules (master_id, day_of_week);

CREATE TABLE schedule_breaks (
    id BIGSERIAL PRIMARY KEY,
    schedule_id BIGINT NOT NULL REFERENCES schedules(id) ON DELETE CASCADE,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    CONSTRAINT chk_break_time CHECK (start_time < end_time)
);

CREATE TABLE schedule_exceptions (
    id BIGSERIAL PRIMARY KEY,
    master_id BIGINT NOT NULL REFERENCES masters(id),
    exception_date DATE NOT NULL,
    working BOOLEAN NOT NULL,
    start_time TIME,
    end_time TIME,
    CONSTRAINT uk_schedule_exception_master_date UNIQUE (master_id, exception_date),
    CONSTRAINT chk_exception_working_time CHECK (
        (NOT working) OR (start_time IS NOT NULL AND end_time IS NOT NULL AND start_time < end_time)
    )
);

CREATE TABLE appointments (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    master_id BIGINT NOT NULL REFERENCES masters(id),
    service_id BIGINT NOT NULL REFERENCES services(id),
    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    comment TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_appointment_time CHECK (start_at < end_at),
    CONSTRAINT chk_appointment_price CHECK (price >= 0),
    CONSTRAINT chk_appointment_status CHECK (
        status IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'REJECTED')
    )
);

CREATE INDEX idx_appointments_user ON appointments (user_id);
CREATE INDEX idx_appointments_master_time ON appointments (master_id, start_at, end_at);
CREATE INDEX idx_appointments_status ON appointments (status);

CREATE TABLE appointment_status_history (
    id BIGSERIAL PRIMARY KEY,
    appointment_id BIGINT NOT NULL REFERENCES appointments(id),
    changed_by_user_id BIGINT NOT NULL REFERENCES users(id),
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    comment TEXT,
    changed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_history_old_status CHECK (
        old_status IS NULL OR old_status IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'REJECTED')
    ),
    CONSTRAINT chk_history_new_status CHECK (
        new_status IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'REJECTED')
    )
);

CREATE INDEX idx_status_history_appointment ON appointment_status_history (appointment_id, changed_at);

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    appointment_id BIGINT NOT NULL UNIQUE REFERENCES appointments(id),
    amount NUMERIC(12, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    paid_at TIMESTAMPTZ,
    external_reference VARCHAR(255),
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT chk_payment_status CHECK (status IN ('PENDING', 'PAID', 'REFUNDED', 'CANCELLED'))
);
