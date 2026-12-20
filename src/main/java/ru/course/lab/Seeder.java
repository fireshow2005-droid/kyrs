package ru.course.lab;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Демо-данные при первом запуске.
 *
 * <p>Создаёт специальности, трёх врачей с фото, клиента, администратора и слоты.
 * Все вставки идемпотентны: повторный запуск не создаёт дубликатов и не
 * перезаписывает выбранные администратором фото.</p>
 */
public final class Seeder {
    // Формат даты и времени для DATETIME MySQL.
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Утилитарный класс не создаётся.
    private Seeder() {
    }

    /** Заполняет базу демонстрационными данными при старте приложения. */
    // Служебный процесс: ДЕМО-ДАННЫЕ
    public static void seed() {
        // Специальности; specialty() возвращает id после INSERT IGNORE.
        long therapist = specialty("Терапевт");
        long cardiologist = specialty("Кардиолог");
        long neurologist = specialty("Невролог");

        // Три врача, клиент и администратор. Пароли хешируются при первой вставке.
        User doctor = seedUser("doctor@lab.ru", "doctor123", "Иванова Анна Сергеевна", "+7 900 000-00-01", "DOCTOR");
        User doctor2 = seedUser("doctor2@lab.ru", "doctor123", "Петров Михаил Андреевич", "+7 900 000-00-02", "DOCTOR");
        User doctor3 = seedUser("doctor3@lab.ru", "doctor123", "Соколов Артём Игоревич", "+7 900 000-00-04", "DOCTOR");
        seedUser("client@lab.ru", "client123", "Сидоров Павел Викторович", "+7 900 000-00-03", "CLIENT");
        seedUser("admin@lab.ru", "admin123", "Администратор клиники", "+7 900 000-00-05", "ADMIN");

        // Профили врачей: специальность, стаж, описание и фото для каталога.
        seedProfile(doctor.getId(), therapist, 12, "Терапевт, профилактические приёмы.", "/images/doctors/doctor-1.jpg");
        seedProfile(doctor2.getId(), cardiologist, 9, "Кардиолог, диагностика и наблюдение.", "/images/doctors/doctor-2.jpg");
        seedProfile(doctor3.getId(), neurologist, 7, "Невролог, диагностика и наблюдение.", "/images/doctors/doctor-3.jpg");

        // Слоты на три следующих дня с шагом 30 минут, по шесть слотов в день.
        seedSlots(doctor.getId(), LocalTime.of(9, 0));
        seedSlots(doctor2.getId(), LocalTime.of(11, 0));
        seedSlots(doctor3.getId(), LocalTime.of(14, 0));
    }

    /** Создаёт специальность, если её ещё нет, и возвращает id. */
    private static long specialty(String name) {
        // INSERT IGNORE безопасен благодаря UNIQUE(name).
        Db.update("INSERT IGNORE INTO specialties (name) VALUES (?)", name);
        Long id = Db.queryOne("SELECT id FROM specialties WHERE name = ?", rs -> rs.getLong(1), name);
        if (id == null) {
            throw new IllegalStateException("Специальность не создана: " + name);
        }
        return id;
    }

    /** Создаёт пользователя, если его email ещё не зарегистрирован. */
    private static User seedUser(String email, String password, String fullName, String phone, String role) {
        Long id = Db.queryOne("SELECT id FROM users WHERE email = ?", rs -> rs.getLong(1), email);
        if (id == null) {
            id = Db.insert("INSERT INTO users (email, password_hash, full_name, phone, role) VALUES (?, ?, ?, ?, ?)",
                    email, PasswordUtil.hash(password), fullName, phone, role);
        }
        // Возвращаем объект для дальнейшего создания профиля/слотов.
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setRole(role);
        user.setActive(true);
        return user;
    }

    /**
     * Создаёт профиль врача. Если база старая и профиль уже есть, но фото пусто,
     * заполняет photo_url — это делает Seeder миграционно удобным.
     */
    private static void seedProfile(long userId, long specialtyId, int experience, String bio, String photoUrl) {
        if (Db.queryOne("SELECT user_id FROM doctor_profiles WHERE user_id = ?", rs -> rs.getLong(1), userId) == null) {
            Db.update("INSERT INTO doctor_profiles (user_id, specialty_id, experience_years, bio, photo_url) VALUES (?, ?, ?, ?, ?)",
                    userId, specialtyId, experience, bio, photoUrl);
        } else {
            // При первом обновлении старой базы добавит фото, не затирая выбранное администратором.
            Db.update("UPDATE doctor_profiles SET photo_url = ? WHERE user_id = ? AND (photo_url IS NULL OR photo_url = '')",
                    photoUrl, userId);
        }
    }

    /** Создаёт шесть слотов в день на три дня вперёд. */
    private static void seedSlots(long doctorId, LocalTime start) {
        for (int day = 1; day <= 3; day++) {
            LocalDate date = LocalDate.now().plusDays(day);
            for (int i = 0; i < 6; i++) {
                LocalDateTime from = LocalDateTime.of(date, start).plusMinutes(i * 30L);
                // UNIQUE(doctor_id, starts_at) + INSERT IGNORE защищают от дублей.
                Db.update("INSERT IGNORE INTO slots (doctor_id, starts_at, ends_at) VALUES (?, ?, ?)",
                        doctorId, from.format(FORMAT), from.plusMinutes(30).format(FORMAT));
            }
        }
    }
}
