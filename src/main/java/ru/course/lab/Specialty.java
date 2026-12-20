package ru.course.lab;

/**
 * Специальность врача (таблица specialties).
 * Используется в каталоге, форме создания врача и административной форме.
 */
public class Specialty {
    // Первичный ключ специальности.
    private long id;
    // Название, например «Терапевт».
    private String name;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
