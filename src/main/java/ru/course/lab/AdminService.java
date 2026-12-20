package ru.course.lab;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Статистика для панели администратора.
 *
 * <p>Отдельной таблицы статистики нет: все показатели считаются COUNT-запросами
 * по пяти существующим таблицам. LinkedHashMap сохраняет порядок карточек,
 * в котором они выводятся в admin.jsp.</p>
 */
public class AdminService {

    /** Возвращает набор счётчиков для обзорной страницы администратора. */
    // СТАТИСТИКА АДМИНИСТРАТОРА
    public Map<String, Long> stats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        // Пользователи и распределение по ролям.
        stats.put("users", count("SELECT COUNT(*) FROM users"));
        stats.put("doctors", count("SELECT COUNT(*) FROM users WHERE role = 'DOCTOR'"));
        stats.put("clients", count("SELECT COUNT(*) FROM users WHERE role = 'CLIENT'"));

        // Справочник и расписание.
        stats.put("specialties", count("SELECT COUNT(*) FROM specialties"));
        stats.put("slots", count("SELECT COUNT(*) FROM slots"));

        // Приёмы по статусам.
        stats.put("appointments", count("SELECT COUNT(*) FROM appointments"));
        stats.put("booked", count("SELECT COUNT(*) FROM appointments WHERE status = 'BOOKED'"));
        stats.put("completed", count("SELECT COUNT(*) FROM appointments WHERE status = 'COMPLETED'"));
        stats.put("cancelled", count("SELECT COUNT(*) FROM appointments WHERE status = 'CANCELLED'"));
        return stats;
    }

    /** Выполняет один COUNT и возвращает 0 вместо null. */
    private long count(String sql) {
        Long value = Db.queryOne(sql, rs -> rs.getLong(1));
        return value == null ? 0 : value;
    }
}
