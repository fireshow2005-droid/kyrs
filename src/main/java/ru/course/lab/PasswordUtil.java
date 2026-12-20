package ru.course.lab;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Хеширование пароля средствами JDK: случайная соль + SHA-256.
 *
 * <p>Формат хранения в users.password_hash: base64(соль):base64(хеш).
 * Открытый пароль в базу не записывается. Для проверки используется
 * MessageDigest.isEqual (сравнение за постоянное время).</p>
 */
public final class PasswordUtil {
    // Криптостойкий генератор случайной соли.
    private static final SecureRandom RANDOM = new SecureRandom();

    // Утилитарный класс не создаётся.
    private PasswordUtil() {
    }

    /** Создаёт соль, считает SHA-256(соль + пароль) и возвращает строку для БД. */
    // Служебный процесс: ХЕШИРОВАНИЕ ПАРОЛЯ
    public static String hash(String password) {
        byte[] salt = new byte[16];      // 128 бит случайной соли
        RANDOM.nextBytes(salt);
        byte[] hash = digest(salt, password);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Проверяет пароль по сохранённой строке salt:hash.
     * При повреждённом/неполном значении возвращает false, а не бросает исключение.
     */
    public static boolean verify(String password, String stored) {
        if (stored == null || !stored.contains(":")) {
            return false;
        }
        String[] parts = stored.split(":", 2);
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            // Сравнение за постоянное время защищает от атаки по времени.
            return MessageDigest.isEqual(expected, digest(salt, password));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    /** Считает SHA-256 от соли и пароля в UTF-8. */
    private static byte[] digest(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(password.getBytes(StandardCharsets.UTF_8));
            return md.digest();
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 недоступен", exception);
        }
    }
}
