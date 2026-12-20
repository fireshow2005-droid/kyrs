package ru.course.lab;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Сервис расписания: свободные слоты, полное расписание и генерация окон.
 *
 * <p>Слоты принадлежат врачу. Публично показываются только свободные будущие
 * слоты; врачу и администратору доступно полное расписание. Генерация
 * выполняется в транзакции, повторные слоты пропускаются через INSERT IGNORE.</p>
 */
// Сервис: SCHEDULE — расписание, генерация и удаление слотов.
public class ScheduleService {
    // Единый формат строк для DATETIME в MySQL и для JSP.
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Свободные будущие слоты для публичной карточки врача. */
    // ПРОСМОТР РАСПИСАНИЯ
    public List<Slot> publicSlots(long doctorId) {
        return Db.query("""
                SELECT id, doctor_id, starts_at, ends_at, booked
                FROM slots
                WHERE doctor_id = ? AND booked = 0 AND starts_at > NOW()
                ORDER BY starts_at
                """, ScheduleService::mapSlot, doctorId);
    }

    /** Полное расписание врача: и свободные, и занятые, и прошедшие слоты. */
    // ПРОСМОТР РАСПИСАНИЯ
    public List<Slot> schedule(long doctorId) {
        return Db.query("""
                SELECT id, doctor_id, starts_at, ends_at, booked
                FROM slots WHERE doctor_id = ? ORDER BY starts_at
                """, ScheduleService::mapSlot, doctorId);
    }

    /**
     * Создаёт слоты врача на дату и интервал.
     *
     * <p>Пример: дата 2026-12-21, start 09:00, end 12:00, minutes 30 —
     * получится 6 слотов по 30 минут. Ограничения: длительность 10–240 минут,
     * не более 100 слотов за раз, первый слот в будущем.</p>
     *
     * @return количество реально вставленных слотов (дубликаты не считаются)
     */
    // ГЕНЕРАЦИЯ РАСПИСАНИЯ
    public int generate(long doctorId, String dateText, String startText, String endText, int minutes) {
        // Разбираем дату и время; пользователь вводит их через input type=date/time.
        LocalDate date;
        LocalTime start;
        LocalTime end;
        try {
            date = LocalDate.parse(dateText);
            start = LocalTime.parse(startText);
            end = LocalTime.parse(endText);
        } catch (Exception exception) {
            throw new ServiceException("Дата должна быть YYYY-MM-DD, время — HH:MM.");
        }

        // Проверяем интервал и допустимую длительность одного приёма.
        if (!start.isBefore(end)) {
            throw new ServiceException("Время окончания должно быть позже начала.");
        }
        if (minutes < 10 || minutes > 240) {
            throw new ServiceException("Длительность слота — от 10 до 240 минут.");
        }

        // Первый слот должен быть в будущем, иначе записаться на него нельзя.
        LocalDateTime first = LocalDateTime.of(date, start);
        if (!first.isAfter(LocalDateTime.now())) {
            throw new ServiceException("Нельзя создавать слоты в прошлом.");
        }

        // Количество слотов и ограничение объёма.
        int count = (int) (Duration.between(start, end).toMinutes() / minutes);
        if (count == 0) {
            throw new ServiceException("Интервал слишком короткий.");
        }
        if (count > 100) {
            throw new ServiceException("За один раз можно создать не более 100 слотов.");
        }

        // Транзакция: либо создаётся вся партия, либо не создаётся ничего.
        return Db.transaction(() -> {
            int created = 0;
            for (int i = 0; i < count; i++) {
                LocalDateTime from = first.plusMinutes((long) i * minutes);
                // INSERT IGNORE не падает на паре «врач + время», если слот уже есть.
                created += Db.update("INSERT IGNORE INTO slots (doctor_id, starts_at, ends_at) VALUES (?, ?, ?)",
                        doctorId, from.format(FORMAT), from.plusMinutes(minutes).format(FORMAT));
            }
            return created;
        });
    }

    /**
     * Удаляет свободный слот врача. Занятый слот удалить нельзя.
     * Используется администратором.
     */
    // УДАЛЕНИЕ СЛОТА
    public void delete(long doctorId, long slotId) {
        // Ограничение booked = 0 защищает историю записей от удаления.
        int updated = Db.update("DELETE FROM slots WHERE id = ? AND doctor_id = ? AND booked = 0", slotId, doctorId);
        if (updated == 0) {
            throw new ServiceException("Слот не найден или уже занят.");
        }
    }

    /** Преобразует строку ResultSet в Slot. */
    private static Slot mapSlot(java.sql.ResultSet rs) throws java.sql.SQLException {
        Slot slot = new Slot();
        slot.setId(rs.getLong("id"));
        slot.setDoctorId(rs.getLong("doctor_id"));
        slot.setStartsAt(rs.getString("starts_at"));
        slot.setEndsAt(rs.getString("ends_at"));
        slot.setBooked(rs.getInt("booked") == 1);
        return slot;
    }
}
