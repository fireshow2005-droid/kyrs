-- Разовая миграция для базы, созданной до появления администратора и фото врачей.
-- Для новой базы этот файл запускать не нужно: всё уже есть в schema.sql.
USE doctor_lab;

ALTER TABLE doctor_profiles ADD COLUMN photo_url VARCHAR(500) NULL AFTER bio;

ALTER TABLE users DROP CONSTRAINT chk_users_role;
ALTER TABLE users ADD CONSTRAINT chk_users_role CHECK (role IN ('CLIENT', 'DOCTOR', 'ADMIN'));
