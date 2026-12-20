package ru.course.lab;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Слушатель жизненного цикла веб-приложения Tomcat.
 *
 * <p>При старте контекста открывает JDBC-соединение, создаёт таблицы по
 * schema.sql и заполняет демо-данные. При остановке контекста закрывает
 * соединение, чтобы не оставлять открытых ресурсов.</p>
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    /** Запускается один раз при старте приложения. */
    @Override
    public void contextInitialized(ServletContextEvent event) {
        // Служебный процесс: ЗАПУСК ПРИЛОЖЕНИЯ
        Db.init();     // MySQL + schema.sql
        Seeder.seed(); // специальности, врачи, клиент, админ, слоты
    }

    /** Запускается при остановке или переразвёртывании WAR. */
    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Db.close();
    }
}
