package ru.course.lab;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Сервлет учётной записи: показывает формы, регистрирует, входит и выходит.
 *
 * <p>Маршрут /auth/*. GET отвечает за страницы и выход, POST — за отправку
 * форм регистрации и входа. После входа сессия получает атрибут user.</p>
 */
@WebServlet("/auth/*")
public class AuthServlet extends HttpServlet {
    // Сервис проверяет данные и пароль; сервлет управляет HTTP и сессией.
    private final AuthService auth = new AuthService();

    /** GET: страница входа, страница регистрации или выход из системы. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();

        // ВЫХОД ИЗ СИСТЕМЫ
        // Инвалидируем стандартную HttpSession Tomcat.
        if ("/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            AuthSupport.redirect(request, response, "/auth/login");
            return;
        }

        // Показываем нужную форму без отправки данных.
        if ("/register".equals(path)) {
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    /**
     * POST: обрабатывает регистрацию и вход.
     *
     * <p>При ошибке возвращает форму с текстом ServiceException и сохранёнными
     * значениями полей. После успешного входа направляет пользователя в кабинет
     * его роли: /admin, /doctor/schedule или /appointments.</p>
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        try {
            // РЕГИСТРАЦИЯ КЛИЕНТА
            if ("/register".equals(path)) {
                auth.register(request.getParameter("email"), request.getParameter("password"),
                        request.getParameter("fullName"), request.getParameter("phone"));
                // После регистрации не создаём сессию автоматически — просим войти.
                AuthSupport.redirect(request, response, "/auth/login?registered=1");
                return;
            }

            // ВХОД В СИСТЕМУ
            User user = auth.login(request.getParameter("email"), request.getParameter("password"));
            // Сессия Tomcat хранит объект пользователя между запросами.
            request.getSession().setAttribute("user", user);
            // У каждого пользователя свой стартовый раздел.
            AuthSupport.redirect(request, response,
                    user.isAdmin() ? "/admin" : user.isDoctor() ? "/doctor/schedule" : "/appointments");
        } catch (ServiceException exception) {
            // Показываем бизнес-ошибку в той же форме, не теряя введённые поля.
            request.setAttribute("error", exception.getMessage());
            request.setAttribute("email", request.getParameter("email"));
            request.setAttribute("fullName", request.getParameter("fullName"));
            request.setAttribute("phone", request.getParameter("phone"));
            request.getRequestDispatcher("/register".equals(path) ? "/register.jsp" : "/login.jsp")
                    .forward(request, response);
        }
    }
}
