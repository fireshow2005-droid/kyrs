package ru.course.lab;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Кабинет врача: просмотр расписания и создание слотов.
 *
 * <p>Маршрут /doctor/schedule доступен только роли DOCTOR.
 * GET показывает все слоты врача, POST разбирает форму и вызывает
 * ScheduleService.generate для текущего пользователя из сессии.</p>
 */
@WebServlet("/doctor/schedule")
public class ScheduleServlet extends HttpServlet {
    // Сервис работает с слотами только текущего врача.
    private final ScheduleService schedule = new ScheduleService();

    /** GET: показать расписание текущего врача. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // requireRole вернёт null, если гость уже перенаправлен или роль чужая.
        User user = AuthSupport.requireRole(request, response, "DOCTOR");
        if (user == null) {
            return;
        }
        // ПРОСМОТР РАСПИСАНИЯ
        request.setAttribute("slots", schedule.schedule(user.getId()));
        request.getRequestDispatcher("/doctor-schedule.jsp").forward(request, response);
    }

    /** POST: создать слоты по форме date/start/end/minutes. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Создавать слоты может только врач, причём только себе.
        User user = AuthSupport.requireRole(request, response, "DOCTOR");
        if (user == null) {
            return;
        }
        try {
            // Длительность приходит строкой из select — преобразуем в int.
            int minutes = Integer.parseInt(request.getParameter("minutes"));
            // ГЕНЕРАЦИЯ РАСПИСАНИЯ
            int created = schedule.generate(user.getId(), request.getParameter("date"),
                    request.getParameter("start"), request.getParameter("end"), minutes);
            request.setAttribute("message", "Создано слотов: " + created);
        } catch (NumberFormatException exception) {
            request.setAttribute("error", "Длительность должна быть числом.");
        } catch (ServiceException exception) {
            // Бизнес-ошибку показываем на той же странице, не отдавая 500.
            request.setAttribute("error", exception.getMessage());
        }
        // После POST снова показываем актуальное расписание (без отдельного redirect).
        request.setAttribute("slots", schedule.schedule(user.getId()));
        request.getRequestDispatcher("/doctor-schedule.jsp").forward(request, response);
    }
}
