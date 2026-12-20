package ru.course.lab;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Публичный каталог врачей и карточка врача.
 *
 * <p>GET /doctors без параметра id показывает поиск по ФИО.
 * GET /doctors?id=... показывает врача и его свободные будущие слоты.
 * Вход для просмотра не требуется.</p>
 */
@WebServlet("/doctors")
public class DoctorServlet extends HttpServlet {
    // Сервис каталога и сервис слотов используются только для чтения.
    private final DoctorService doctors = new DoctorService();
    private final ScheduleService schedule = new ScheduleService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idText = request.getParameter("id");

        // Ветка карточки врача: /doctors?id=1.
        if (idText != null && !idText.isBlank()) {
            try {
                // КАТАЛОГ ВРАЧЕЙ (карточка врача).
                long id = Long.parseLong(idText);
                Doctor doctor = doctors.findById(id);
                List<Slot> slots = schedule.publicSlots(id);
                request.setAttribute("doctor", doctor);
                request.setAttribute("slots", slots);
                request.getRequestDispatcher("/doctor.jsp").forward(request, response);
            } catch (NumberFormatException | ServiceException exception) {
                // Некорректный id и несуществующий врач дают одинаковый 404.
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Врач не найден");
            }
            return;
        }

        // КАТАЛОГ ВРАЧЕЙ (список и поиск по ФИО).
        request.setAttribute("doctors", doctors.search(request.getParameter("q")));
        request.setAttribute("q", request.getParameter("q"));
        request.getRequestDispatcher("/doctors.jsp").forward(request, response);
    }
}
