-- V2__add_specialist_fields.sql
-- Добавление полей для специалистов по охране труда

ALTER TABLE users ADD COLUMN position VARCHAR(255);
ALTER TABLE users ADD COLUMN specialization VARCHAR(255);
ALTER TABLE users ADD COLUMN certificate_number VARCHAR(100);
