package ru.course.lab;

/**
 * Пользователь системы.
 *
 * <p>Один класс описывает три роли: CLIENT (клиент), DOCTOR (врач) и ADMIN
 * (администратор). Роль приходит из таблицы users и используется для проверки
 * доступа в AuthSupport и в сервлетах.</p>
 */
public class User {
    // Первичный ключ записи в таблице users.
    private long id;
    // Email — логин пользователя.
    private String email;
    // Хеш пароля (соль + SHA-256); открытый пароль в объекте не хранится.
    private String passwordHash;
    // ФИО и телефон для отображения в интерфейсе.
    private String fullName;
    private String phone;
    // Роль: CLIENT, DOCTOR или ADMIN.
    private String role;
    // Признак активности: отключённый пользователь не может войти.
    private boolean active;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** Русское название роли для JSP-страниц. */
    public String getRoleTitle() {
        if ("DOCTOR".equals(role)) return "Врач";
        if ("ADMIN".equals(role)) return "Администратор";
        return "Клиент";
    }

    /** Проверка роли врача. */
    public boolean isDoctor() { return "DOCTOR".equals(role); }

    /** Проверка роли клиента. */
    public boolean isClient() { return "CLIENT".equals(role); }

    /** Проверка роли администратора. */
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
