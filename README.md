# МедЗапись — курсовой проект

Веб-приложение для онлайн-записи на приём к врачу:

```text
Java 17 → Tomcat 8.5+ / 9 → Servlet → JSP/JSTL → JDBC → MySQL
```

Проект находится отдельно от основного приложения:

```text
C:\Projects\doctor-lab
```

## Что внутри

- **5 таблиц:** `users`, `specialties`, `doctor_profiles`, `slots`, `appointments`.
- **7 бизнес-процессов:**
  1. регистрация клиента;
  2. вход и выход;
  3. каталог врачей;
  4. генерация расписания врачом;
  5. запись к врачу;
  6. отмена приёма;
  7. завершение приёма.
- **3 роли:** `CLIENT`, `DOCTOR`, `ADMIN` (администратор).
- **11 JSP-страниц**, CSS и немного JavaScript.
- **`HttpSession`** Tomcat вместо собственных сессий.
- **JDBC + MySQL** вместо SQLite.

Без администратора, отзывов, статистики, документов, переноса и истории событий.

## Стек

| Технология | Версия / примечание |
|---|---|
| Java | 17 |
| Tomcat | 8.5+ или 9.x (обязательно `javax.servlet`, не Tomcat 10 с `jakarta`) |
| Servlet API | 3.1.0, scope `provided` |
| JSP | Tomcat 8.5+ / 9 |
| JSTL | 1.2 |
| JDBC | `java.sql` |
| MySQL | 8.x или MariaDB 10.4+ (XAMPP) |
| MySQL Connector/J | 8.4.0 |
| Maven | 3.9+ |
| JUnit | 5.10.2 |

Других библиотек нет: без Jackson, jBCrypt, Spring, Hibernate, React и npm.

## Структура

Java-файлы лежат в одном пакете `ru.course.lab`, без вложенных `model/service/servlet/web`:

```text
projects/doctor-lab/
├── pom.xml
├── README.md
├── openspec/
│   ├── config.yaml
│   └── specs/
├── src/main/java/ru/course/lab/
│   ├── AdminService.java
│   ├── AdminServlet.java
│   ├── AppContextListener.java
│   ├── Appointment.java
│   ├── AppointmentService.java
│   ├── AppointmentServlet.java
│   ├── AuthService.java
│   ├── AuthServlet.java
│   ├── AuthSupport.java
│   ├── Db.java
│   ├── Doctor.java
│   ├── DoctorService.java
│   ├── DoctorServlet.java
│   ├── HomeServlet.java
│   ├── PasswordUtil.java
│   ├── ScheduleService.java
│   ├── ScheduleServlet.java
│   ├── Seeder.java
│   ├── ServiceException.java
│   ├── Slot.java
│   ├── Specialty.java
│   └── User.java
├── src/main/resources/
│   └── schema.sql
├── src/main/webapp/
│   ├── index.jsp
│   ├── login.jsp
│   ├── register.jsp
│   ├── doctors.jsp
│   ├── doctor.jsp
│   ├── client.jsp
│   ├── doctor-schedule.jsp
│   ├── doctor-appointments.jsp
│   ├── admin.jsp
│   ├── admin-doctors.jsp
│   ├── admin-appointments.jsp
│   ├── css/style.css
│   ├── css/clinical-calm.css
│   ├── css/lab.css
│   ├── images/clinic/reception.jpg
│   ├── images/doctors/doctor-1.jpg
│   ├── images/doctors/doctor-2.jpg
│   ├── images/doctors/doctor-3.jpg
│   ├── js/app.js
│   ├── js/demo-login.js
│   └── WEB-INF/web.xml
└── src/test/java/ru/course/lab/
    └── PasswordUtilTest.java
```

## Запуск с XAMPP

### 1. Maven и Java 17

В проекте есть `build.bat` — он сам подставляет JDK 17 из:

```text
C:\Projects\my-app\.tools\jdk-17.0.21+9
C:\Projects\my-app\.tools\apache-maven-3.9.9
```

Запусти в `cmd`:

```bat
cd /d C:\Projects\doctor-lab
build.bat
```

После сборки появится:

```text
target\doctor-lab.war
```

Если хочешь запускать команду `mvn` вручную, открой **новый** терминал и проверь:

```bat
mvn -version
```

Должно быть `Java version: 17...`. В пользовательской переменной `JAVA_HOME` уже прописан JDK 17; уже открытые терминалы нужно перезапустить.

### 2. Создать базу данных в MySQL XAMPP

Запусти **MySQL** в XAMPP Control Panel.

В `cmd`:

```bat
C:\xampp\mysql\bin\mysql.exe -u root
```

Выполнить:

```sql
CREATE DATABASE doctor_lab
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
EXIT;
```

Можно сделать то же через phpMyAdmin.

Таблицы создадутся автоматически при первом запуске приложения из `schema.sql`.

### 3. Подключение к БД

По умолчанию приложение использует:

```text
URL:      jdbc:mysql://localhost:3306/doctor_lab?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false
USER:     root
PASSWORD: пусто
```

Это стандартные настройки XAMPP. Файл `C:\xampp\tomcat\bin\setenv.bat` уже создан и указывает Tomcat на JDK 17:

```bat
@echo off
set "JAVA_HOME=C:\Projects\my-app\.tools\jdk-17.0.21+9"
set "JRE_HOME="
```

Если база была создана до появления администратора и фото врачей, один раз выполни `migration-admin-photo.sql`:

```bat
C:\xampp\mysql\bin\mysql.exe -u root < migration-admin-photo.sql
```

Если у тебя задан пароль root, добавь в этот же файл:

```bat
set "DB_URL=jdbc:mysql://localhost:3306/doctor_lab?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false"
set "DB_USER=root"
set "DB_PASSWORD=ваш_пароль"
```

Переменные окружения должны существовать до запуска Tomcat.

### 4. Развернуть WAR в XAMPP Tomcat

В `cmd`:

```bat
cd /d C:\Projects\doctor-lab
deploy-xampp.bat
```

Скрипт копирует `target\doctor-lab.war` в:

```text
C:\xampp\tomcat\webapps\doctor-lab.war
```

### 5. Запустить и открыть

В XAMPP Control Panel запусти:

- MySQL;
- Tomcat.

Если Tomcat уже был запущен до настройки `setenv.bat`, нажми **Stop**, затем снова **Start** — Tomcat должен перезапуститься на JDK 17. Можно также полностью закрыть и снова открыть XAMPP Control Panel.

Открыть:

```text
http://localhost:8080/doctor-lab/
```

В XAMPP установлен Tomcat 8.5.96. Проект совместим с Tomcat 8.5+ и 9: используются `javax.servlet`, Servlet API 3.1, JSP/JSTL 1.2. Tomcat 10 с `jakarta.servlet` не подойдёт.

Если Tomcat уже был запущен, копирование WAR обычно переразвернёт контекст `doctor-lab`; при ошибке перезапусти Tomcat.

### 6. Демо-аккаунты

```text
Клиент: client@lab.ru / client123
Врач:   doctor@lab.ru / doctor123
Врач 2: doctor2@lab.ru / doctor123
Врач 3: doctor3@lab.ru / doctor123
Админ:  admin@lab.ru / admin123
```

При первом запуске `AppContextListener` создаст таблицы и демо-данные.

### 7. Остановить

В XAMPP Control Panel нажми **Stop** у Tomcat и MySQL.

### Если Tomcat отдельный

Для отдельного Tomcat 8.5+ / 9:

```bat
copy target\doctor-lab.war C:\путь_к_tomcat\webapps\
```

Запусти `C:\путь_к_tomcat\bin\startup.bat` с `JAVA_HOME`, указывающим на JDK 17. URL всё равно:

```text
http://localhost:8080/doctor-lab/
```

### Если что-то не работает

- **`mvn -version` показывает Java 8 или 26** — запусти `build.bat`; он принудительно использует JDK 17.
- **Ошибка подключения к MySQL** — MySQL должен быть запущен в XAMPP; база `doctor_lab` создана; пароль root совпадает с `DB_PASSWORD`.
- **404** — проверь, что WAR лежит в `C:\xampp\tomcat\webapps\doctor-lab.war`, и открывай URL с `/doctor-lab/`.
- **Ошибка JSP/JSTL** — нужен Tomcat 8.5+ или 9 с `javax.servlet` и JSTL 1.2; Tomcat 10 не подходит без миграции.
- **Таблицы не создались** — смотри `C:\xampp\tomcat\logs\catalina.*.log`.

## Страницы

| URL | Назначение |
|---|---|
| `/doctor-lab/` | главная страница |
| `/doctor-lab/auth/login` | вход |
| `/doctor-lab/auth/register` | регистрация клиента |
| `/doctor-lab/doctors` | каталог врачей |
| `/doctor-lab/doctors?id=1` | карточка врача |
| `/doctor-lab/appointments` | приёмы клиента/врача |
| `/doctor-lab/doctor/schedule` | расписание врача |
| `/doctor-lab/admin` | панель администратора |
| `/doctor-lab/admin/doctors` | врачи, специальности, расписание для админа |
| `/doctor-lab/admin/appointments` | все приёмы для админа |

## Администратор

Демо-доступ:

```text
admin@lab.ru / admin123
```

Права администратора:

- просмотр статистики по пользователям, врачам, слотам и приёмам;
- создание специальностей;
- создание врачей с паролем, специальностью, стажем, описанием и фото;
- редактирование врача, смена фото и включение/отключение врача;
- генерация слотов для любого врача;
- удаление свободных слотов любого врача;
- просмотр всех приёмов клиники;
- отмена любого активного приёма с причиной.

Публичный каталог и карточка врача показывают фото из `images/doctors/`. Если фото не задано, выводится буквенный аватар.

## Проверка

```bash
mvn test
```

Сейчас проверяется хеширование пароля. Для полной проверки нужны MySQL и Tomcat:

1. открыть `http://localhost:8080/doctor-lab/`;
2. войти как клиент;
3. открыть врача и записаться на свободный слот;
4. отменить запись;
5. войти врачом, сгенерировать слоты и завершить приём после его окончания.

## Частые проблемы

### Ошибка подключения к MySQL

Проверить:

- MySQL запущен;
- база `doctor_lab` создана;
- `DB_USER` и `DB_PASSWORD` заданы;
- пользователь имеет права на `doctor_lab`.

### 404 после запуска

Проверить:

- WAR лежит в `webapps`;
- Tomcat распаковал его в `webapps/doctor-lab`;
- URL содержит `/doctor-lab/`;
- используется Tomcat 8.5+ или 9, а не Tomcat 10.

### Ошибка `jakarta.servlet` или JSTL

Проект использует `javax.servlet`. Для Tomcat 8.5+ / 9 нужны Servlet API 3.1 и JSTL 1.2. Tomcat 10 использует `jakarta.servlet` и без миграции не подойдёт.

### Не создались таблицы

Открыть `logs/catalina.*.log` в Tomcat. Причина обычно — MySQL недоступен или неверные `DB_URL/DB_USER/DB_PASSWORD`.

## Ограничения

- нет CSRF-защиты и HTTPS;
- пароль хранится как соль + SHA-256;
- одно JDBC-соединение с `synchronized`;
- нет пула соединений;
- без отзывов, документов, переноса и истории событий; статистика — только простая сводка администратора по пяти таблицам;
- JSP-страницы не проходят сложную валидацию.

## Поиск по коду

Во всех Java-файлах есть подробные русские комментарии: назначение класса, поля, методы, проверки, SQL и шаги транзакций.

Для быстрого перехода к бизнес-процессам ищите в IDE:

```text
Ctrl+Shift+F → ЗАПИСЬ К ВРАЧУ
```

Примеры:

- `// ЗАПИСЬ К ВРАЧУ`;
- `// ОТМЕНА ПРИЁМА`;
- `// ГЕНЕРАЦИЯ РАСПИСАНИЯ`;
- `// СОЗДАНИЕ ВРАЧА`;
- `// СТАТИСТИКА АДМИНИСТРАТОРА`.

Дополнительные метки:

- `// Сервлет:` — сервлеты и их маршруты;
- `// Сервис:` — бизнес-сервисы;
- `// Слой данных:` — комментарии JDBC/MySQL;
- JSP-комментарии `<!-- ... -->`.

Полный список тегов и файлов: [TAGS.md](TAGS.md).

## OpenSpec

Требования к проекту:

```text
openspec/
├── config.yaml
└── specs/
    ├── identity/authentication/spec.md
    ├── catalog/doctors/spec.md
    ├── scheduling/slots/spec.md
    ├── appointments/booking/spec.md
    ├── persistence/schema/spec.md
    └── admin/management/spec.md
```

Проверка OpenSpec:

```bash
openspec validate --all --strict
```

Результат: 6 спецификаций, 6 passed, 0 failed.

Основной `C:\Projects\my-app\openspec` не изменялся.
