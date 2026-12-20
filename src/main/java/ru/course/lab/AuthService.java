package ru.course.lab;

import java.util.Locale;

/**
 * Сервис аутентификации: регистрация клиента и вход пользователя.
 *
 * <p>Здесь нет HTTP и JSP — только бизнес-правила и SQL через Db.
 * Пароль проверяется по хешу, сессию создаёт уже AuthServlet.</p>
 */
// Сервис: AUTH — регистрация и вход.
public class AuthService {

    /**
     * Регистрирует нового клиента.
     *
     * <p>Email приводится к нижнему регистру, проверяется уникальность,
     * пароль должен быть не короче 8 символов. Роль всегда CLIENT: выбрать
     * роль врача или администратора через форму нельзя.</p>
     *
     * @return сохранённый пользователь с ролью CLIENT
     */
    // РЕГИСТРАЦИЯ КЛИЕНТА
    public User register(String email, String password, String fullName, String phone) {
        // Приводим email к единому виду, чтобы поиск дублей не зависел от регистра.
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        // Проверяем обязательные поля и минимальную длину пароля.
        if (cleanEmail.isEmpty() || password == null || password.length() < 8
                || fullName == null || fullName.isBlank() || phone == null || phone.isBlank()) {
            throw new ServiceException("Заполните email, пароль (не менее 8 символов), ФИО и телефон.");
        }

        // Проверяем, что такой email ещё не зарегистрирован.
        if (Db.queryOne("SELECT id FROM users WHERE email = ?", rs -> rs.getLong(1), cleanEmail) != null) {
            throw new ServiceException("Пользователь с таким email уже существует.");
        }

        // Вставляем пользователя с ролью CLIENT и хешем пароля.
        long id = Db.insert("INSERT INTO users (email, password_hash, full_name, phone, role) VALUES (?, ?, ?, ?, 'CLIENT')",
                cleanEmail, PasswordUtil.hash(password), fullName.trim(), phone.trim());
        return findById(id);
    }

    /**
     * Проверяет логин и пароль.
     *
     * <p>Для неверного email и неверного пароля возвращается одно общее сообщение,
     * чтобы не раскрывать существование учётной записи. Отключённый пользователь
     * также не получает сессию.</p>
     *
     * @return активный пользователь для помещения в HttpSession
     */
    // ВХОД В СИСТЕМУ
    public User login(String email, String password) {
        // Нормализуем email перед поиском в users.
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        // Ищем пользователя вместе с хешем пароля.
        User user = Db.queryOne(
                "SELECT id, email, password_hash, full_name, phone, role, is_active FROM users WHERE email = ?",
                AuthService::mapUser, cleanEmail);

        // Проверяем пароль по сохранённой соли и хешу.
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new ServiceException("Неверный email или пароль.");
        }
        if (!user.isActive()) {
            throw new ServiceException("Учётная запись отключена.");
        }
        return user;
    }

    /** Загружает пользователя по id (например, после регистрации). */
    public User findById(long id) {
        return Db.queryOne(
                "SELECT id, email, password_hash, full_name, phone, role, is_active FROM users WHERE id = ?",
                AuthService::mapUser, id);
    }

    /** Преобразует строку ResultSet в объект User. */
    static User mapUser(java.sql.ResultSet rs) throws java.sql.SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getInt("is_active") == 1);
        return user;
    }
}
