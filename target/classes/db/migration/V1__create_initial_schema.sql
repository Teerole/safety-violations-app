-- V1__create_initial_schema.sql
-- Создание начальной схемы базы данных для приложения "Охрана труда"

-- =====================================================
-- РОЛИ И ПОЛЬЗОВАТЕЛИ
-- =====================================================

-- Таблица ролей
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Таблица пользователей
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    avatar_url VARCHAR(500),
    is_active BOOLEAN DEFAULT true,
    is_tracking_enabled BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Связь пользователей и ролей (многие-ко-многим)
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- =====================================================
-- УСЛУГИ И ЗАЯВКИ
-- =====================================================

-- Таблица услуг
CREATE TABLE services (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Таблица заявок на услуги
CREATE TABLE service_requests (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    specialist_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    service_id BIGINT NOT NULL REFERENCES services(id) ON DELETE CASCADE,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- НОВОСТИ
-- =====================================================

CREATE TABLE news (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    image_url VARCHAR(500),
    author_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    is_published BOOLEAN DEFAULT false,
    published_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- МЕССЕНДЖЕР
-- =====================================================

CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,
    sender_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    receiver_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    is_read BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- ОТЗЫВЫ
-- =====================================================

CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    specialist_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    request_id BIGINT REFERENCES service_requests(id) ON DELETE SET NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- СПРАВОЧНАЯ ИНФОРМАЦИЯ И FAQ
-- =====================================================

CREATE TABLE faq (
    id BIGSERIAL PRIMARY KEY,
    question VARCHAR(500) NOT NULL,
    answer TEXT NOT NULL,
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true
);

CREATE TABLE reference_info (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(100),
    document_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- НАРУШЕНИЯ БЕЗОПАСНОСТИ
-- =====================================================

CREATE TABLE violation_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    color_code VARCHAR(7) DEFAULT '#FF0000'
);

CREATE TABLE violations (
    id BIGSERIAL PRIMARY KEY,
    reporter_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id BIGINT REFERENCES violation_categories(id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    severity VARCHAR(50) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(50) NOT NULL DEFAULT 'REPORTED',
    location VARCHAR(500),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    image_url VARCHAR(500),
    incident_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- ЧЕК-ЛИСТЫ БЕЗОПАСНОСТИ
-- =====================================================

CREATE TABLE checklists (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    created_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
    is_template BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE checklist_items (
    id BIGSERIAL PRIMARY KEY,
    checklist_id BIGINT NOT NULL REFERENCES checklists(id) ON DELETE CASCADE,
    item_text VARCHAR(500) NOT NULL,
    is_completed BOOLEAN DEFAULT false,
    sort_order INTEGER DEFAULT 0,
    completed_at TIMESTAMP,
    completed_by BIGINT REFERENCES users(id) ON DELETE SET NULL
);

-- =====================================================
-- УВЕДОМЛЕНИЯ
-- =====================================================

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    is_read BOOLEAN DEFAULT false,
    reference_type VARCHAR(50),
    reference_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- ЖУРНАЛ АУДИТА
-- =====================================================

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT,
    old_value TEXT,
    new_value TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- SHEQSY: ГЕОЛОКАЦИЯ
-- =====================================================

CREATE TABLE location_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    address VARCHAR(500),
    accuracy DECIMAL(10, 2),
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- SHEQSY: SOS ОПОВЕЩЕНИЯ
-- =====================================================

CREATE TABLE sos_alerts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    address VARCHAR(500),
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    description TEXT,
    responder_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP,
    resolved_at TIMESTAMP
);

-- =====================================================
-- SHEQSY: ТАЙМЕРЫ ЗАДАЧ
-- =====================================================

CREATE TABLE task_timers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    task_name VARCHAR(255) NOT NULL,
    description TEXT,
    duration_minutes INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expected_end_at TIMESTAMP NOT NULL,
    confirmed_at TIMESTAMP
);

-- =====================================================
-- SHEQSY: ПОДТВЕРЖДЕНИЯ БЕЗОПАСНОСТИ
-- =====================================================

CREATE TABLE safety_confirmations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    timer_id BIGINT REFERENCES task_timers(id) ON DELETE SET NULL,
    confirmation_type VARCHAR(50) NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    notes TEXT,
    confirmed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- ИНДЕКСЫ
-- =====================================================

-- Пользователи
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_is_active ON users(is_active);

-- Заявки
CREATE INDEX idx_service_requests_user_id ON service_requests(user_id);
CREATE INDEX idx_service_requests_specialist_id ON service_requests(specialist_id);
CREATE INDEX idx_service_requests_status ON service_requests(status);

-- Сообщения
CREATE INDEX idx_messages_sender_id ON messages(sender_id);
CREATE INDEX idx_messages_receiver_id ON messages(receiver_id);
CREATE INDEX idx_messages_created_at ON messages(created_at DESC);

-- Нарушения
CREATE INDEX idx_violations_reporter_id ON violations(reporter_id);
CREATE INDEX idx_violations_status ON violations(status);
CREATE INDEX idx_violations_severity ON violations(severity);
CREATE INDEX idx_violations_created_at ON violations(created_at DESC);

-- Уведомления
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);
CREATE INDEX idx_notifications_created_at ON notifications(created_at DESC);

-- Геолокация
CREATE INDEX idx_location_logs_user_id ON location_logs(user_id);
CREATE INDEX idx_location_logs_recorded_at ON location_logs(recorded_at DESC);

-- SOS
CREATE INDEX idx_sos_alerts_user_id ON sos_alerts(user_id);
CREATE INDEX idx_sos_alerts_status ON sos_alerts(status);
CREATE INDEX idx_sos_alerts_created_at ON sos_alerts(created_at DESC);

-- Таймеры
CREATE INDEX idx_task_timers_user_id ON task_timers(user_id);
CREATE INDEX idx_task_timers_status ON task_timers(status);
CREATE INDEX idx_task_timers_expected_end_at ON task_timers(expected_end_at);

-- Аудит
CREATE INDEX idx_audit_log_user_id ON audit_log(user_id);
CREATE INDEX idx_audit_log_entity_type ON audit_log(entity_type);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at DESC);

-- =====================================================
-- НАЧАЛЬНЫЕ ДАННЫЕ
-- =====================================================

-- Роли
INSERT INTO roles (name, description) VALUES
    ('ROLE_USER', 'Пользователь (работник)'),
    ('ROLE_SPECIALIST', 'Специалист по охране труда'),
    ('ROLE_ADMIN', 'Администратор системы');

-- Категории нарушений
INSERT INTO violation_categories (name, description, color_code) VALUES
    ('Нарушение ТБ', 'Нарушение техники безопасности', '#FF4444'),
    ('Пожарная безопасность', 'Нарушения пожарной безопасности', '#FF8800'),
    ('Электробезопасность', 'Нарушения электробезопасности', '#FFCC00'),
    ('СИЗ', 'Отсутствие/неправильное использование СИЗ', '#4444FF'),
    ('Производственная санитария', 'Нарушения санитарных норм', '#44AA44'),
    ('Организация труда', 'Нарушения организации рабочего процесса', '#AA44AA'),
    ('Другое', 'Прочие нарушения', '#888888');

-- FAQ
INSERT INTO faq (question, answer, sort_order) VALUES
    ('Как зарегистрироваться в системе?', 'Для регистрации нажмите кнопку "Регистрация" на главной странице и заполните форму.', 1),
    ('Как сообщить о нарушении?', 'Перейдите в раздел "Нарушения" и нажмите "Сообщить о нарушении". Заполните форму с описанием.', 2),
    ('Как связаться со специалистом?', 'Выберите услугу в каталоге и оставьте заявку. Специалист свяжется с вами через мессенджер.', 3),
    ('Что делать в экстренной ситуации?', 'Используйте кнопку SOS в разделе "Безопасность". Сигнал будет немедленно отправлен ответственным лицам.', 4),
    ('Как работает таймер задач?', 'Таймер позволяет отслеживать выполнение опасных работ. По истечении времени нужно подтвердить безопасность.', 5);

-- Справочная информация
INSERT INTO reference_info (title, content, category) VALUES
    ('Правила охраны труда', 'Основные правила охраны труда на производстве...', 'Нормативные документы'),
    ('Требования к СИЗ', 'Средства индивидуальной защиты должны соответствовать...', 'СИЗ'),
    ('Порядок действий при ЧС', 'При возникновении чрезвычайной ситуации необходимо...', 'Безопасность');
