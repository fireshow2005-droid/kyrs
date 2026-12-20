package ru.course.lab;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Проверка хеширования пароля: соль + SHA-256, корректный и неверный пароль.
 */
class PasswordUtilTest {
    /** Пароль не хранится открытым текстом и проверяется методом verify. */
    @Test
    void hashAndVerify() {
        // Хеш должен отличаться от исходной строки.
        String hash = PasswordUtil.hash("client123");
        assertNotEquals("client123", hash);
        // Правильный пароль проходит проверку.
        assertTrue(PasswordUtil.verify("client123", hash));
        // Неверный пароль не проходит.
        assertFalse(PasswordUtil.verify("wrong", hash));
    }
}
