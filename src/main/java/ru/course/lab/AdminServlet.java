package ru.course.lab;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Сервлет панели администратора.
 *
 * <p>Маршрут /admin/* доступен только роли ADMIN. GET показывает обзор,
 * врачей или все приёмы. POST обрабатывает действия форм: специальности,
 * врачей, слоты и отмену любого приёма.</p>
 */
@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    // Сервисы используются через публичные методы; SQL остаётся в сервисах.
    private final DoctorService doctors = new DoctorService();
    private final ScheduleService schedule = new ScheduleService();
    private final AppointmentService appointments = new AppointmentService();
    private final AdminService admin = new AdminService();

    /** GET: обзор, раздел врачей или раздел всех приёмов. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Проверка роли до любой загрузки данных.
        User user = AuthSupport.requireRole(request, response, "ADMIN");
        if (user == null) {
            return;
        }
        String path = request.getPathInfo();

        // /admin или /admin/ — обзор со статистикой.
        if (path == null || path.isEmpty() || "/".equals(path)) {
            request.setAttribute("stats", admin.stats());
            request.getRequestDispatcher("/admin.jsp").forward(request, response);
            return;
        }
        if ("/doctors".equals(path)) {
            showDoctors(request, response);
            return;
        }
        if ("/appointments".equals(path)) {
            // ПРОСМОТР ПРИЁМОВ (все записи клиники).
            request.setAttribute("appointments", appointments.listAll());
            request.getRequestDispatcher("/admin-appointments.jsp").forward(request, response);
            return;
        }
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    /** POST: диспетчер действий администратора. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthSupport.requireRole(request, response, "ADMIN");
        if (user == null) {
            return;
        }
        String path = request.getPathInfo();
        try {
            if ("/doctors".equals(path)) {
                handleDoctors(request, response);
                return;
            }

            // ОТМЕНА ПРИЁМА (администратор может отменить любую запись).
            if ("/appointments".equals(path) && "cancel".equals(request.getParameter("action"))) {
                appointments.cancel(parseLong(request.getParameter("id")), user.getId(), "ADMIN",
                        request.getParameter("reason"));
                AuthSupport.redirect(request, response, "/admin/appointments?ok=cancelled");
                return;
            }
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (NumberFormatException exception) {
            // Некорректный id — показываем форму с понятной ошибкой.
            request.setAttribute("error", "Некорректное числовое значение.");
            forwardAfterError(request, response, path);
        } catch (ServiceException exception) {
            // Ошибка бизнес-правила не должна превращаться в 500.
            request.setAttribute("error", exception.getMessage());
            forwardAfterError(request, response, path);
        }
    }

    /**
     * Разбирает action формы администратора для врачей и расписания.
     */
    private void handleDoctors(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String action = request.getParameter("action");

        // УПРАВЛЕНИЕ СПЕЦИАЛЬНОСТЯМИ
        if ("createSpecialty".equals(action)) {
            doctors.createSpecialty(request.getParameter("name"));
            AuthSupport.redirect(request, response, "/admin/doctors?ok=specialty");
            return;
        }

        // СОЗДАНИЕ ВРАЧА
        if ("createDoctor".equals(action)) {
            Doctor doctor = doctors.createDoctor(
                    request.getParameter("email"), request.getParameter("password"),
                    request.getParameter("fullName"), request.getParameter("phone"),
                    parseLong(request.getParameter("specialtyId")), parseInt(request.getParameter("experienceYears")),
                    request.getParameter("bio"), request.getParameter("photoUrl"));
            AuthSupport.redirect(request, response, "/admin/doctors?doctorId=" + doctor.getId() + "&ok=doctor");
            return;
        }

        // ИЗМЕНЕНИЕ ВРАЧА
        if ("updateDoctor".equals(action)) {
            long id = parseLong(request.getParameter("doctorId"));
            doctors.updateDoctor(id, request.getParameter("fullName"), request.getParameter("phone"),
                    parseLong(request.getParameter("specialtyId")), parseInt(request.getParameter("experienceYears")),
                    request.getParameter("bio"), request.getParameter("photoUrl"),
                    request.getParameter("active") != null);
            AuthSupport.redirect(request, response, "/admin/doctors?doctorId=" + id + "&ok=updated");
            return;
        }

        // ГЕНЕРАЦИЯ РАСПИСАНИЯ (администратор создаёт слоты любому врачу).
        if ("generateSlots".equals(action)) {
            long doctorId = parseLong(request.getParameter("doctorId"));
            int created = schedule.generate(doctorId, request.getParameter("date"), request.getParameter("start"),
                    request.getParameter("end"), parseInt(request.getParameter("minutes")));
            AuthSupport.redirect(request, response, "/admin/doctors?doctorId=" + doctorId + "&ok=slots&created=" + created);
            return;
        }

        // УДАЛЕНИЕ СЛОТА (только свободного слота выбранного врача).
        if ("deleteSlot".equals(action)) {
            long doctorId = parseLong(request.getParameter("doctorId"));
            schedule.delete(doctorId, parseLong(request.getParameter("slotId")));
            AuthSupport.redirect(request, response, "/admin/doctors?doctorId=" + doctorId + "&ok=slotDeleted");
            return;
        }
        throw new ServiceException("Неизвестное действие.");
    }

    /** Загружает данные для admin-doctors.jsp: врачей, специальности, формы и расписание. */
    private void showDoctors(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // УПРАВЛЕНИЕ ВРАЧАМИ
        request.setAttribute("doctors", doctors.adminDoctors());
        request.setAttribute("specialties", doctors.specialties());

        // ?edit=ID — показать форму редактирования выбранного врача.
        String edit = request.getParameter("edit");
        if (edit != null && !edit.isBlank()) {
            try {
                request.setAttribute("editDoctor", doctors.adminDoctor(parseLong(edit)));
            } catch (NumberFormatException | ServiceException exception) {
                request.setAttribute("error", "Врач для редактирования не найден.");
            }
        }

        // ?doctorId=ID — показать блок расписания выбранного врача.
        String doctorId = request.getParameter("doctorId");
        if (doctorId != null && !doctorId.isBlank()) {
            try {
                Doctor selected = doctors.adminDoctor(parseLong(doctorId));
                request.setAttribute("selectedDoctor", selected);
                request.setAttribute("slots", schedule.schedule(selected.getId()));
            } catch (NumberFormatException | ServiceException exception) {
                request.setAttribute("error", "Врач для расписания не найден.");
            }
        }
        request.getRequestDispatcher("/admin-doctors.jsp").forward(request, response);
    }

    /** При ошибке POST возвращает ту же страницу с сообщением и актуальными данными. */
    private void forwardAfterError(HttpServletRequest request, HttpServletResponse response, String path)
            throws ServletException, IOException {
        if ("/doctors".equals(path)) {
            showDoctors(request, response);
        } else {
            request.setAttribute("appointments", appointments.listAll());
            request.getRequestDispatcher("/admin-appointments.jsp").forward(request, response);
        }
    }

    /** Разбор id из формы; пустое или нечисловое значение даёт NumberFormatException. */
    private static long parseLong(String value) {
        return Long.parseLong(value == null ? "" : value.trim());
    }

    /** Разбор целого числа из select/input (стаж, длительность слота). */
    private static int parseInt(String value) {
        return Integer.parseInt(value == null ? "" : value.trim());
    }
}
