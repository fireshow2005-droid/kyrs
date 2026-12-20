package ru.course.lab;

/**
 * Врач для каталога, карточки и панели администратора.
 *
 * <p>Объект собирается из JOIN таблиц users, doctor_profiles и specialties.
 * Публичные страницы используют имя, специальность, стаж, описание и фото;
 * администратор дополнительно видит email, телефон и признак активности.</p>
 */
public class Doctor {
    // Идентификатор пользователя (users.id) и он же врач в doctor_profiles.
    private long id;
    // ФИО врача.
    private String fullName;
    // Название и id специальности.
    private String specialtyName;
    private long specialtyId;
    // Стаж в годах и описание для карточки.
    private int experienceYears;
    private String bio;
    // Путь к фото относительно контекста приложения.
    private String photoUrl;
    // Контакты нужны только администратору.
    private String email;
    private String phone;
    // Активный врач показывается публично; отключённый — только в админке.
    private boolean active;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public long getSpecialtyId() { return specialtyId; }
    public void setSpecialtyId(long specialtyId) { this.specialtyId = specialtyId; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
