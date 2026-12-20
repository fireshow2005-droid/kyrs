package ru.course.lab;

/**
 * Запись на приём с данными, подготовленными для JSP.
 *
 * <p>Содержит идентификаторы участников, имена клиента и врача, специальность,
 * время слота, статус и причину отмены. Объект не является таблицей: он
 * собирается из JOIN в AppointmentService.</p>
 */
public class Appointment {
    // Идентификатор записи.
    private long id;
    // Идентификаторы клиента, врача и слота.
    private long clientId;
    private long doctorId;
    private long slotId;
    // Имена и специальность для отображения в списках.
    private String clientName;
    private String doctorName;
    private String specialtyName;
    // Время начала и окончания слота.
    private String startsAt;
    private String endsAt;
    // Статус: BOOKED, CANCELLED или COMPLETED.
    private String status;
    // Причина отмены (если запись отменена).
    private String cancelReason;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getClientId() { return clientId; }
    public void setClientId(long clientId) { this.clientId = clientId; }

    public long getDoctorId() { return doctorId; }
    public void setDoctorId(long doctorId) { this.doctorId = doctorId; }

    public long getSlotId() { return slotId; }
    public void setSlotId(long slotId) { this.slotId = slotId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public String getStartsAt() { return startsAt; }
    public void setStartsAt(String startsAt) { this.startsAt = startsAt; }

    public String getEndsAt() { return endsAt; }
    public void setEndsAt(String endsAt) { this.endsAt = endsAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    /** Русское название статуса для бейджа в JSP. */
    public String getStatusTitle() {
        if ("BOOKED".equals(status)) return "Запланирован";
        if ("CANCELLED".equals(status)) return "Отменён";
        if ("COMPLETED".equals(status)) return "Завершён";
        return status;
    }
}
