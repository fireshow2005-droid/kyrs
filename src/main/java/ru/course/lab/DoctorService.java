package ru.course.lab;

import java.util.List;
import java.util.Locale;

/**
 * Сервис врачей: публичный каталог и административное управление.
 *
 * <p>Чтение идёт через JOIN users + doctor_profiles + specialties.
 * Публичные методы показывают только активных врачей; admin-методы видят всех.
 * Создание и изменение врача выполняются в транзакции Db.</p>
 */
// Сервис: DOCTOR — каталог, специальности, управление врачами.
public class DoctorService {

    // Общая часть SELECT, чтобы публичные и административные запросы возвращали одинаковые поля.
    private static final String SELECT = """
            SELECT u.id, u.full_name, u.email, u.phone, u.is_active,
                   dp.specialty_id, sp.name AS specialty_name,
                   dp.experience_years, dp.bio, dp.photo_url
            FROM users u
            JOIN doctor_profiles dp ON dp.user_id = u.id
            JOIN specialties sp ON sp.id = dp.specialty_id
            """;

    /**
     * Публичный поиск активных врачей по части ФИО.
     * Пустой query означает «показать всех».
     */
    // КАТАЛОГ ВРАЧЕЙ
    public List<Doctor> search(String query) {
        // LIKE с параметром %...% безопасен: значение уходит через PreparedStatement.
        String like = "%" + (query == null ? "" : query.trim()) + "%";
        return Db.query(SELECT + """
                WHERE u.role = 'DOCTOR' AND u.is_active = 1 AND u.full_name LIKE ?
                ORDER BY u.full_name
                """, DoctorService::mapDoctor, like);
    }

    /** Публичная карточка активного врача; неактивный считается ненайденным. */
    // КАТАЛОГ ВРАЧЕЙ
    public Doctor findById(long id) {
        Doctor doctor = Db.queryOne(SELECT + """
                WHERE u.id = ? AND u.role = 'DOCTOR' AND u.is_active = 1
                """, DoctorService::mapDoctor, id);
        if (doctor == null) {
            throw new ServiceException("Врач не найден.");
        }
        return doctor;
    }

    /** Все врачи для администратора, включая отключённых. */
    // УПРАВЛЕНИЕ ВРАЧАМИ
    public List<Doctor> adminDoctors() {
        return Db.query(SELECT + """
                WHERE u.role = 'DOCTOR'
                ORDER BY u.full_name
                """, DoctorService::mapDoctor);
    }

    /** Карточка любого врача для редактирования или расписания администратором. */
    // УПРАВЛЕНИЕ ВРАЧАМИ
    public Doctor adminDoctor(long id) {
        Doctor doctor = Db.queryOne(SELECT + """
                WHERE u.id = ? AND u.role = 'DOCTOR'
                """, DoctorService::mapDoctor, id);
        if (doctor == null) {
            throw new ServiceException("Врач не найден.");
        }
        return doctor;
    }

    /** Справочник специальностей для форм администратора. */
    // УПРАВЛЕНИЕ СПЕЦИАЛЬНОСТЯМИ
    public List<Specialty> specialties() {
        return Db.query("SELECT id, name FROM specialties ORDER BY name",
                rs -> {
                    Specialty specialty = new Specialty();
                    specialty.setId(rs.getLong("id"));
                    specialty.setName(rs.getString("name"));
                    return specialty;
                });
    }

    /** Создаёт специальность, отклоняя пустое и повторяющееся название. */
    // УПРАВЛЕНИЕ СПЕЦИАЛЬНОСТЯМИ
    public Specialty createSpecialty(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) {
            throw new ServiceException("Укажите название специальности.");
        }
        // Проверяем дубликат до INSERT, чтобы вернуть понятную ошибку.
        if (Db.queryOne("SELECT id FROM specialties WHERE name = ?", rs -> rs.getLong(1), clean) != null) {
            throw new ServiceException("Такая специальность уже существует.");
        }
        long id = Db.insert("INSERT INTO specialties (name) VALUES (?)", clean);
        Specialty specialty = new Specialty();
        specialty.setId(id);
        specialty.setName(clean);
        return specialty;
    }

    /**
     * Создаёт врача: пользователя с ролью DOCTOR и его профиль.
     * Обе вставки выполняются в одной транзакции.
     */
    // СОЗДАНИЕ ВРАЧА
    public Doctor createDoctor(String email, String password, String fullName, String phone,
                               long specialtyId, int experienceYears, String bio, String photoUrl) {
        // Проверяем обязательные поля и приводим email к нижнему регистру.
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (cleanEmail.isEmpty() || password == null || password.length() < 8
                || fullName == null || fullName.isBlank() || phone == null || phone.isBlank()) {
            throw new ServiceException("Заполните ФИО, email, телефон и пароль (не менее 8 символов).");
        }
        if (experienceYears < 0 || experienceYears > 60) {
            throw new ServiceException("Стаж должен быть от 0 до 60 лет.");
        }

        // Проверяем ссылочную целостность до транзакции.
        requireSpecialty(specialtyId);
        if (Db.queryOne("SELECT id FROM users WHERE email = ?", rs -> rs.getLong(1), cleanEmail) != null) {
            throw new ServiceException("Пользователь с таким email уже существует.");
        }

        long id = Db.transaction(() -> {
            // Сначала пользователь-врач; роль в форму не передаётся.
            long userId = Db.insert(
                    "INSERT INTO users (email, password_hash, full_name, phone, role) VALUES (?, ?, ?, ?, 'DOCTOR')",
                    cleanEmail, PasswordUtil.hash(password), fullName.trim(), phone.trim());
            // Затем профиль с фото; пустые текст и URL сохраняем как NULL.
            Db.update("INSERT INTO doctor_profiles (user_id, specialty_id, experience_years, bio, photo_url) VALUES (?, ?, ?, ?, ?)",
                    userId, specialtyId, experienceYears, trimToNull(bio), trimToNull(photoUrl));
            return userId;
        });
        return adminDoctor(id);
    }

    /**
     * Изменяет ФИО, телефон, активность и профиль врача.
     * Пароль и email здесь не меняются.
     */
    // ИЗМЕНЕНИЕ ВРАЧА
    public Doctor updateDoctor(long id, String fullName, String phone, long specialtyId,
                               int experienceYears, String bio, String photoUrl, boolean active) {
        if (fullName == null || fullName.isBlank() || phone == null || phone.isBlank()) {
            throw new ServiceException("Заполните ФИО и телефон.");
        }
        if (experienceYears < 0 || experienceYears > 60) {
            throw new ServiceException("Стаж должен быть от 0 до 60 лет.");
        }
        requireSpecialty(specialtyId);
        adminDoctor(id); // Проверяем, что это существующий врач.

        Db.transaction(() -> {
            // Обновляем пользовательскую часть и активность.
            Db.update("UPDATE users SET full_name = ?, phone = ?, is_active = ? WHERE id = ? AND role = 'DOCTOR'",
                    fullName.trim(), phone.trim(), active ? 1 : 0, id);
            // Обновляем медицинский профиль.
            Db.update("UPDATE doctor_profiles SET specialty_id = ?, experience_years = ?, bio = ?, photo_url = ? WHERE user_id = ?",
                    specialtyId, experienceYears, trimToNull(bio), trimToNull(photoUrl), id);
            return null;
        });
        return adminDoctor(id);
    }

    /** Проверяет, что специальность существует (FK-ошибку заменяем понятной). */
    private void requireSpecialty(long id) {
        if (Db.queryOne("SELECT id FROM specialties WHERE id = ?", rs -> rs.getLong(1), id) == null) {
            throw new ServiceException("Специальность не найдена.");
        }
    }

    /** Пустую строку превращает в null, чтобы не хранить пустые тексты и ссылки. */
    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /** Преобразует строку JOIN-запроса в Doctor. */
    private static Doctor mapDoctor(java.sql.ResultSet rs) throws java.sql.SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(rs.getLong("id"));
        doctor.setFullName(rs.getString("full_name"));
        doctor.setEmail(rs.getString("email"));
        doctor.setPhone(rs.getString("phone"));
        doctor.setActive(rs.getInt("is_active") == 1);
        doctor.setSpecialtyId(rs.getLong("specialty_id"));
        doctor.setSpecialtyName(rs.getString("specialty_name"));
        doctor.setExperienceYears(rs.getInt("experience_years"));
        doctor.setBio(rs.getString("bio"));
        doctor.setPhotoUrl(rs.getString("photo_url"));
        return doctor;
    }
}
