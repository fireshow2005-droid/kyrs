package ru.course.lab;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Небольшие помощники для проверки входа и ролей через HttpSession.
 *
 * <p>Логин и роль хранятся в стандартной сессии Tomcat. Сервлеты вызывают
 * requireRole(...) и при получении null сразу завершают обработку:
 * гость уже перенаправлен на вход, а пользователь с чужой ролью получил 403.</p>
 */
public final class AuthSupport {
    // Утилитарный класс не создаётся.
    private AuthSupport() {
    }

    /** Возвращает текущего пользователя из сессии или null, если сессии нет. */
    public static User current(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }

    /**
     * Проверяет, что пользователь вошёл.
     * Если нет — перенаправляет на /auth/login и возвращает null.
     */
    public static User requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = current(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return null;
        }
        return user;
    }

    /**
     * Проверяет вход и требуемую роль.
     *
     * @param role CLIENT, DOCTOR или ADMIN
     * @return пользователь, если роль совпала; иначе null после редиректа или 403
     */
    public static User requireRole(HttpServletRequest request, HttpServletResponse response, String role) throws IOException {
        User user = requireLogin(request, response);
        if (user == null) {
            return null;
        }
        if (!role.equals(user.getRole())) {
            // Недостаточно прав: администратор не становится клиентом и наоборот.
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Недостаточно прав");
            return null;
        }
        return user;
    }

    /** Редирект внутри контекста /doctor-lab на указанный путь. */
    public static void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }
}
