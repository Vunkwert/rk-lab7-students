CREATE TABLE IF NOT EXISTS departments (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INTEGER NOT NULL,
    group_name VARCHAR(50) NOT NULL,
    department_id BIGINT REFERENCES departments(id) ON DELETE SET NULL
);

INSERT INTO departments (title) VALUES
    ('ПИН-123'),
    ('ИВТ-123'),
    ('ПИН-120')
ON CONFLICT DO NOTHING;

INSERT INTO students (name, age, group_name, department_id) VALUES
    ('Иван Иванов', 20, 'ПИН-123', 1),
    ('Анна Смирнова', 21, 'ПИН-123', 1),
    ('Дмитрий Соколов', 19, 'ИВТ-123', 2),
    ('Елена Волкова', 22, 'ПИН-120', 3);