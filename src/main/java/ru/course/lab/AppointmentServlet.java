package ru.course.lab;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Сервлет записей: список приёмов, запись, отмена и завершение.
 *
 * <p>Маршрут /appointments. Клиент видит и отменяет свои записи, врач видит
 * свои приёмы, отменяет и завершает их. Администратор перенаправляется
 * в свой раздел /admin/appointments и работает только через AdminServlet.</p>
 */
@WebServlet("/appointments")
public class AppointmentServlet extends HttpServlet {
    // Вся бизнес-логика записей находится в сервисе.
    private final AppointmentService appointments = new AppointmentService();

    /** GET: показать список приёмов текущего клиента или врача. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthSupport.requireLogin(request, response);
        if (user == null) {
            return;
        }
        // У администратора свой список всех приёмов.
        if (user.isAdmin()) {
            AuthSupport.redirect(request, response, "/admin/appointments");
            return;
        }
        showList(request, response, user);
    }

    /**
     * POST: обрабатывает действие из формы.
     * action=book — клиент записывается; action=cancel — отмена;
     * action=complete — врач завершает приём.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthSupport.requireLogin(request, response);
        if (user == null) {
            return;
        }
        if (user.isAdmin()) {
            AuthSupport.redirect(request, response, "/admin/appointments");
            return;
        }

        String action = request.getParameter("action");
        try {
            // ЗАПИСЬ К ВРАЧУ (только клиент).
            if ("book".equals(action) && user.isClient()) {
                appointments.book(user.getId(), Long.parseLong(request.getParameter("slotId")));
                AuthSupport.redirect(request, response, "/appointments?ok=booked");
                return;
            }

            // ОТМЕНА ПРИЁМА (клиент — свою, врач — свой приём).
            if ("cancel".equals(action)) {
                appointments.cancel(Long.parseLong(request.getParameter("id")), user.getId(), user.getRole(),
                        request.getParameter("reason"));
                AuthSupport.redirect(request, response, "/appointments?ok=cancelled");
                return;
            }

            // ЗАВЕРШЕНИЕ ПРИЁМА (только врач).
            if ("complete".equals(action) && user.isDoctor()) {
                appointments.complete(Long.parseLong(request.getParameter("id")), user.getId());
                AuthSupport.redirect(request, response, "/appointments?ok=completed");
                return;
            }

            request.setAttribute("error", "Действие недоступно.");
        } catch (NumberFormatException exception) {
            request.setAttribute("error", "Некорректный идентификатор.");
        } catch (ServiceException exception) {
            // Бизнес-ошибка (занятый слот, чужая запись, приём ещё идёт) — в форму.
            request.setAttribute("error", exception.getMessage());
        }
        showList(request, response, user);
    }

    /** Выбирает JSP и список по роли: врач видит приёмы врача, клиент — клиента. */
    private void showList(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        // ПРОСМОТР ПРИЁМОВ
        if (user.isDoctor()) {
            request.setAttribute("appointments", appointments.listByDoctor(user.getId()));
            request.getRequestDispatcher("/doctor-appointments.jsp").forward(request, response);
        } else {
            request.setAttribute("appointments", appointments.listByClient(user.getId()));
            request.getRequestDispatcher("/client.jsp").forward(request, response);
        }
    }
}
