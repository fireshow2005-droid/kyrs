package ru.course.lab;

/**
 * Слот врача — один временной интервал для записи.
 *
 * <p>Признак booked меняется атомарно в AppointmentService.book; отдельная
 * таблица занятости не нужна.</p>
 */
public class Slot {
    // Первичный ключ слота.
    private long id;
    // Владелец слота — пользователь с ролью DOCTOR.
    private long doctorId;
    // Время в формате yyyy-MM-dd HH:mm:ss (строки удобно выводить в JSP).
    private String startsAt;
    private String endsAt;
    // true — слот занят активной записью.
    private boolean booked;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getDoctorId() { return doctorId; }
    public void setDoctorId(long doctorId) { this.doctorId = doctorId; }

    public String getStartsAt() { return startsAt; }
    public void setStartsAt(String startsAt) { this.startsAt = startsAt; }

    public String getEndsAt() { return endsAt; }
    public void setEndsAt(String endsAt) { this.endsAt = endsAt; }

    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }
}
