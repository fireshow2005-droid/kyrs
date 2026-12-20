package ru.course.lab;

/**
 * Ожидаемая ошибка бизнес-правила.
 *
 * <p>Сервисы бросают её при неверных данных, занятом слоте, чужой записи и т.п.
 * Сервлеты перехватывают сообщение и показывают его пользователю в форме.</p>
 */
public class ServiceException extends RuntimeException {
    // Текст ошибки предназначен для показа человеку.
    public ServiceException(String message) {
        super(message);
    }
}
