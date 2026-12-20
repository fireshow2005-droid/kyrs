package ru.course.lab;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Слой работы с MySQL через JDBC.
 *
 * <p>Одно соединение и synchronized-методы — простой вариант для курсового
 * проекта. Все пользовательские значения передаются через PreparedStatement.
 * Здесь же находятся общие методы query/update/insert и управление транзакцией.</p>
 */
public final class Db {

    /** Преобразует одну строку ResultSet в объект предметной области. */
    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** Тело транзакции: возвращает результат типа T или бросает исключение. */
    @FunctionalInterface
    public interface Work<T> {
        T run() throws Exception;
    }

    // Одно общее соединение; методы синхронизированы, чтобы не делить его между потоками Tomcat.
    private static Connection connection;

    // Утилитарный класс не создаётся.
    private Db() {
    }

    /**
     * Открывает соединение с MySQL, читает параметры окружения и выполняет schema.sql.
     * Вызывается из AppContextListener при старте веб-приложения.
     */
    // Служебный процесс: ИНИЦИАЛИЗАЦИЯ БАЗЫ ДАННЫХ
    public static synchronized void init() {
        try {
            // Параметры можно переопределить через окружение Tomcat/XAMPP.
            String url = env("DB_URL", "jdbc:mysql://localhost:3306/doctor_lab?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false");
            String user = env("DB_USER", "root");
            String password = env("DB_PASSWORD", "");
            // Явно загружаем драйвер MySQL Connector/J.
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, user, password);
            connection.setAutoCommit(true); // обычные запросы вне транзакций коммитятся сразу
            executeSchema();               // CREATE TABLE IF NOT EXISTS ...
        } catch (Exception exception) {
            throw new IllegalStateException("Не удалось открыть MySQL. Проверьте DB_URL/DB_USER/DB_PASSWORD и что база создана.", exception);
        }
    }

    /** Возвращает значение переменной окружения или запасное значение. */
    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    /**
     * Читает schema.sql из classpath, удаляет комментарии/пустые строки,
     * разбивает по ';' и выполняет операторы CREATE TABLE.
     */
    private static void executeSchema() throws IOException, SQLException {
        String schema;
        try (InputStream stream = Db.class.getResourceAsStream("/schema.sql")) {
            if (stream == null) {
                throw new IllegalStateException("schema.sql не найден в classpath");
            }
            schema = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }

        // Убираем комментарии -- и пустые строки перед разбиением.
        StringBuilder clean = new StringBuilder();
        for (String line : schema.split("\\R")) {
            if (!line.trim().isEmpty() && !line.trim().startsWith("--")) {
                clean.append(line).append('\n');
            }
        }
        // В schema.sql нет ';' внутри строк, поэтому такое разбиение безопасно.
        for (String sql : clean.toString().split(";")) {
            if (!sql.trim().isEmpty()) {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(sql);
                }
            }
        }
    }

    /**
     * Выполняет SELECT и преобразует все строки через RowMapper.
     *
     * @param sql запрос с ?-параметрами
     * @param mapper правило преобразования строки ResultSet
     * @param parameters значения для ?
     */
    public static synchronized <T> List<T> query(String sql, RowMapper<T> mapper, Object... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            try (ResultSet rs = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapper.map(rs));
                }
                return rows;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Ошибка SQL: " + sql, exception);
        }
    }

    /** Выполняет SELECT и возвращает одну строку или null. */
    public static synchronized <T> T queryOne(String sql, RowMapper<T> mapper, Object... parameters) {
        List<T> rows = query(sql, mapper, parameters);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Выполняет INSERT/UPDATE/DELETE и возвращает число затронутых строк. */
    public static synchronized int update(String sql, Object... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Ошибка SQL: " + sql, exception);
        }
    }

    /** Выполняет INSERT и возвращает сгенерированный AUTO_INCREMENT id. */
    public static synchronized long insert(String sql, Object... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, parameters);
            statement.executeUpdate();
            // Основной путь: драйвер вернул ключ в getGeneratedKeys().
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            // Резервный путь для драйвера, который не вернул ключи.
            try (Statement last = connection.createStatement();
                 ResultSet row = last.executeQuery("SELECT LAST_INSERT_ID()")) {
                if (row.next()) {
                    return row.getLong(1);
                }
            }
            throw new IllegalStateException("Не удалось получить id вставленной строки");
        } catch (SQLException exception) {
            throw new IllegalStateException("Ошибка SQL: " + sql, exception);
        }
    }

    /**
     * Выполняет несколько операций в одной транзакции.
     *
     * <p>Так запись занимает слот вместе с INSERT, отмена освобождает слот,
     * а создание врача атомарно пишет users и doctor_profiles. При любом
     * исключении выполняется rollback.</p>
     */
    public static synchronized <T> T transaction(Work<T> work) {
        try {
            connection.setAutoCommit(false);
            T result = work.run();
            connection.commit();
            return result;
        } catch (RuntimeException exception) {
            rollbackQuietly();
            throw exception;
        } catch (Exception exception) {
            rollbackQuietly();
            throw new IllegalStateException("Ошибка транзакции", exception);
        } finally {
            // Возвращаем обычный режим автокоммита для следующих запросов.
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    /** Подставляет значения в ?-параметры PreparedStatement. Нумерация с 1. */
    private static void bind(PreparedStatement statement, Object... parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }

    /** Откат без маскировки исходной ошибки. */
    private static void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    /** Закрывает соединение при остановке веб-приложения. */
    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
