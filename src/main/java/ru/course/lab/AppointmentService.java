package ru.course.lab;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Сервис записей на приём: запись, списки, отмена и завершение.
 *
 * <p>Все изменения статуса и занятости слота выполняются в транзакциях Db.
 * Строка записи/слота блокируется через SELECT ... FOR UPDATE, чтобы два
 * одновременных запроса не заняли один слот.</p>
 */
// Сервис: APPOINTMENT — запись, просмотр, отмена и завершение приёма.
public class AppointmentService {
    // Формат даты и времени из DATETIME MySQL.
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Записывает клиента на свободный будущий слот.
     *
     * <p>Проверки: слот существует, не занят, время в будущем, врач активен.
     * После проверок слот атомарно помечается booked = 1 и создаётся запись
     * со статусом BOOKED. Всё — в одной транзакции.</p>
     */
    // ЗАПИСЬ К ВРАЧУ
    public void book(long clientId, long slotId) {
        Db.transaction(() -> {
            // Блокируем строку слота на время транзакции.
            Slot slot = Db.queryOne("""
                    SELECT id, doctor_id, starts_at, ends_at, booked
                    FROM slots WHERE id = ? FOR UPDATE
                    """, AppointmentService::mapSlot, slotId);

            // Слот должен существовать и быть свободным.
            if (slot == null) {
                throw new ServiceException("Слот не найден.");
            }
            if (slot.isBooked()) {
                throw new ServiceException("Слот уже занят.");
            }

            // Нельзя записаться на момент, который уже прошёл.
            if (!LocalDateTime.parse(slot.getStartsAt(), FORMAT).isAfter(LocalDateTime.now())) {
                throw new ServiceException("Нельзя записаться на прошедший слот.");
            }

            // Врач должен существовать, иметь роль DOCTOR и быть активным.
            int doctor = Db.queryOne("SELECT COUNT(*) FROM users WHERE id = ? AND role = 'DOCTOR' AND is_active = 1",
                    rs -> rs.getInt(1), slot.getDoctorId());
            if (doctor == 0) {
                throw new ServiceException("Врач недоступен.");
            }

            // Атомарный захват слота: обновится только строка со значением booked = 0.
            if (Db.update("UPDATE slots SET booked = 1 WHERE id = ? AND booked = 0", slotId) == 0) {
                throw new ServiceException("Слот уже занят.");
            }

            // Создаём саму запись; врач берётся из слота, а не из параметров формы.
            Db.update("INSERT INTO appointments (client_id, doctor_id, slot_id, status) VALUES (?, ?, ?, 'BOOKED')",
                    clientId, slot.getDoctorId(), slotId);
            return null;
        });
    }

    /** Список приёмов клиента — только его собственные записи. */
    // ПРОСМОТР ПРИЁМОВ
    public List<Appointment> listByClient(long clientId) {
        return list("a.client_id = ?", clientId);
    }

    /** Список приёмов врача — только записи, где он врач. */
    // ПРОСМОТР ПРИЁМОВ
    public List<Appointment> listByDoctor(long doctorId) {
        return list("a.doctor_id = ?", doctorId);
    }

    /** Все приёмы клиники для администратора. */
    // ПРОСМОТР ПРИЁМОВ (администратор)
    public List<Appointment> listAll() {
        return Db.query("""
                SELECT a.id, a.client_id, a.doctor_id, a.slot_id, a.status, a.cancel_reason,
                       cu.full_name AS client_name, du.full_name AS doctor_name,
                       sp.name AS specialty_name, s.starts_at, s.ends_at
                FROM appointments a
                JOIN users cu ON cu.id = a.client_id
                JOIN users du ON du.id = a.doctor_id
                JOIN doctor_profiles dp ON dp.user_id = a.doctor_id
                JOIN specialties sp ON sp.id = dp.specialty_id
                JOIN slots s ON s.id = a.slot_id
                ORDER BY s.starts_at
                """, AppointmentService::mapAppointment);
    }

    /**
     * Общий SELECT для списков по условию.
     * condition — только внутренний литерал (client_id/doctor_id), не ввод пользователя.
     */
    private List<Appointment> list(String condition, long id) {
        return Db.query("""
                SELECT a.id, a.client_id, a.doctor_id, a.slot_id, a.status, a.cancel_reason,
                       cu.full_name AS client_name, du.full_name AS doctor_name,
                       sp.name AS specialty_name, s.starts_at, s.ends_at
                FROM appointments a
                JOIN users cu ON cu.id = a.client_id
                JOIN users du ON du.id = a.doctor_id
                JOIN doctor_profiles dp ON dp.user_id = a.doctor_id
                JOIN specialties sp ON sp.id = dp.specialty_id
                JOIN slots s ON s.id = a.slot_id
                WHERE """ + " " + condition + " ORDER BY s.starts_at", AppointmentService::mapAppointment, id);
        // condition — только внутренний литерал (client_id/doctor_id), не пользовательский ввод.
    }

    /**
     * Отменяет активную запись.
     *
     * <p>Клиент может отменить только свою запись, врач — только свой приём,
     * ADMIN — любую запись. Статус меняется на CANCELLED, причина сохраняется,
     * а слот снова становится свободным.</p>
     */
    // ОТМЕНА ПРИЁМА
    public void cancel(long appointmentId, long actorId, String role, String reason) {
        Db.transaction(() -> {
            // Блокируем запись и получаем её текущий статус и владельцев.
            Appointment row = findForUpdate(appointmentId);

            // Проверка владельца: администратору разрешено всё.
            if (!"ADMIN".equals(role)) {
                if ("CLIENT".equals(role) && row.getClientId() != actorId) {
                    throw new ServiceException("Это не ваша запись.");
                }
                if ("DOCTOR".equals(role) && row.getDoctorId() != actorId) {
                    throw new ServiceException("Это не ваш приём.");
                }
            }

            // Отменить можно только активную запись.
            if (!"BOOKED".equals(row.getStatus())) {
                throw new ServiceException("Запись уже неактивна.");
            }

            // Условие status = 'BOOKED' защищает от одновременной двойной отмены.
            if (Db.update("UPDATE appointments SET status = 'CANCELLED', cancel_reason = ? WHERE id = ? AND status = 'BOOKED'",
                    reason, appointmentId) == 0) {
                throw new ServiceException("Запись уже неактивна.");
            }

            // Освобождаем слот, чтобы на него снова можно было записаться.
            Db.update("UPDATE slots SET booked = 0 WHERE id = ?", row.getSlotId());
            return null;
        });
    }

    /**
     * Завершает приём.
     *
     * <p>Только врач этого приёма и только после времени окончания слота.
     * Повторное завершение запрещено; статус меняется на COMPLETED.</p>
     */
    // ЗАВЕРШЕНИЕ ПРИЁМА
    public void complete(long appointmentId, long doctorId) {
        Db.transaction(() -> {
            // Блокируем запись и читаем время окончания слота.
            Appointment row = findForUpdate(appointmentId);

            // Завершить чужой приём нельзя.
            if (row.getDoctorId() != doctorId) {
                throw new ServiceException("Это не ваш приём.");
            }
            if (!"BOOKED".equals(row.getStatus())) {
                throw new ServiceException("Запись уже неактивна.");
            }

            // Приём завершается только после окончания слота.
            if (LocalDateTime.parse(row.getEndsAt(), FORMAT).isAfter(LocalDateTime.now())) {
                throw new ServiceException("Приём ещё не закончился.");
            }

            // Фиксируем статус и время завершения.
            if (Db.update("UPDATE appointments SET status = 'COMPLETED', completed_at = NOW() WHERE id = ? AND status = 'BOOKED'",
                    appointmentId) == 0) {
                throw new ServiceException("Запись уже неактивна.");
            }
            return null;
        });
    }

    /** Блокирует запись и подтягивает время окончания слота для проверок отмены/завершения. */
    private Appointment findForUpdate(long id) {
        Appointment row = Db.queryOne("""
                SELECT a.id, a.client_id, a.doctor_id, a.slot_id, a.status, a.cancel_reason, s.ends_at
                FROM appointments a JOIN slots s ON s.id = a.slot_id
                WHERE a.id = ? FOR UPDATE
                """, AppointmentService::mapAppointment, id);
        if (row == null) {
            throw new ServiceException("Запись не найдена.");
        }
        return row;
    }

    /** Преобразует строку слота в Slot. */
    private static Slot mapSlot(java.sql.ResultSet rs) throws java.sql.SQLException {
        Slot slot = new Slot();
        slot.setId(rs.getLong("id"));
        slot.setDoctorId(rs.getLong("doctor_id"));
        slot.setStartsAt(rs.getString("starts_at"));
        slot.setEndsAt(rs.getString("ends_at"));
        slot.setBooked(rs.getInt("booked") == 1);
        return slot;
    }

    /**
     * Преобразует строку JOIN-запроса в Appointment.
     * В запросах отмены/завершения часть колонок с именами может отсутствовать,
     * поэтому они заполняются только при наличии колонки client_name.
     */
    private static Appointment mapAppointment(java.sql.ResultSet rs) throws java.sql.SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getLong("id"));
        a.setClientId(rs.getLong("client_id"));
        a.setDoctorId(rs.getLong("doctor_id"));
        a.setSlotId(rs.getLong("slot_id"));
        a.setStatus(rs.getString("status"));
        a.setCancelReason(rs.getString("cancel_reason"));
        if (hasColumn(rs, "client_name")) {
            a.setClientName(rs.getString("client_name"));
            a.setDoctorName(rs.getString("doctor_name"));
            a.setSpecialtyName(rs.getString("specialty_name"));
            a.setStartsAt(rs.getString("starts_at"));
            a.setEndsAt(rs.getString("ends_at"));
        } else {
            a.setEndsAt(rs.getString("ends_at"));
        }
        return a;
    }

    /** Проверяет, есть ли колонка в текущем ResultSet. */
    private static boolean hasColumn(java.sql.ResultSet rs, String name) throws java.sql.SQLException {
        try {
            rs.findColumn(name);
            return true;
        } catch (java.sql.SQLException exception) {
            return false;
        }
    }
}
