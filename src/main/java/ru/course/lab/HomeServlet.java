package ru.course.lab;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Главная страница приложения.
 *
 * <p>Пустой шаблон @WebServlet("") означает корень контекста: /doctor-lab/.
 * Сервлет загружает активных врачей и передаёт их в index.jsp, где выводятся
 * карточки с фотографиями.</p>
 */
@WebServlet("")
public class HomeServlet extends HttpServlet {
    // Каталог нужен только для чтения врачей.
    private final DoctorService doctors = new DoctorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // КАТАЛОГ ВРАЧЕЙ (публичный список для главной).
        // null означает поиск без фильтра по ФИО: показываем всех активных врачей.
        request.setAttribute("doctors", doctors.search(null));
        // JSP получает готовый список и не содержит SQL.
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
