CREATE TABLE IF NOT EXISTS roles (
    id   SERIAL PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS users (
    id            SERIAL PRIMARY KEY,
    login         TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    full_name     TEXT NOT NULL,
    phone         TEXT NOT NULL,
    email         TEXT NOT NULL,
    role_id       INT  NOT NULL REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS rooms (
    id   SERIAL PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS payment_methods (
    id   SERIAL PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS statuses (
    id   SERIAL PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS applications (
    id                SERIAL PRIMARY KEY,
    user_id           INT NOT NULL REFERENCES users(id),
    room_id           INT NOT NULL REFERENCES rooms(id),
    start_date        DATE NOT NULL,
    payment_method_id INT NOT NULL REFERENCES payment_methods(id),
    status_id         INT NOT NULL DEFAULT 1 REFERENCES statuses(id)
);

CREATE TABLE IF NOT EXISTS reviews (
    id             SERIAL PRIMARY KEY,
    application_id INT  NOT NULL REFERENCES applications(id),
    feedback       TEXT NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO roles (id, name) VALUES (1, 'user'), (2, 'admin')
ON CONFLICT (id) DO NOTHING;

INSERT INTO statuses (id, name) VALUES
    (1, 'Новая'),
    (2, 'Мероприятие назначено'),
    (3, 'Завершено')
ON CONFLICT (id) DO NOTHING;

INSERT INTO payment_methods (id, name) VALUES (1, 'Очно'), (2, 'Перевод по СБП')
ON CONFLICT (id) DO NOTHING;

INSERT INTO rooms (id, name) VALUES (1, 'Аудитория'), (2, 'Коворкинг'), (3, 'Кинозал')
ON CONFLICT (id) DO NOTHING;



