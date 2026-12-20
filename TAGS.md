# Поиск по бизнес-процессам в коде

Во всех Java-классах добавлены подробные русские комментарии: назначение класса, поля, методы, шаги транзакций, проверки и SQL.

Для быстрого перехода к бизнес-процессам ищите в IDE (`Ctrl+Shift+F`):

```text
ЗАПИСЬ К ВРАЧУ
```

## Бизнес-процессы

| Тег в коде | Где искать | Что делает |
|---|---|---|
| `// РЕГИСТРАЦИЯ КЛИЕНТА` | `AuthService.register`, `AuthServlet.doPost` | создаёт клиента с ролью `CLIENT` |
| `// ВХОД В СИСТЕМУ` | `AuthService.login`, `AuthServlet.doPost` | проверяет пароль и создаёт `HttpSession` |
| `// ВЫХОД ИЗ СИСТЕМЫ` | `AuthServlet.doGet` | инвалидирует сессию |
| `// КАТАЛОГ ВРАЧЕЙ` | `DoctorService.search`, `DoctorService.findById`, `DoctorServlet`, `HomeServlet` | каталог, поиск, карточка врача и главная страница |
| `// УПРАВЛЕНИЕ ВРАЧАМИ` | `DoctorService.adminDoctors`, `DoctorService.adminDoctor`, `AdminServlet.showDoctors` | список врачей для администратора |
| `// УПРАВЛЕНИЕ СПЕЦИАЛЬНОСТЯМИ` | `DoctorService.specialties`, `DoctorService.createSpecialty`, `AdminServlet` | справочник специальностей |
| `// СОЗДАНИЕ ВРАЧА` | `DoctorService.createDoctor`, `AdminServlet.handleDoctors` | пользователь `DOCTOR` + профиль в транзакции |
| `// ИЗМЕНЕНИЕ ВРАЧА` | `DoctorService.updateDoctor`, `AdminServlet.handleDoctors` | ФИО, телефон, стаж, фото, активность |
| `// ПРОСМОТР РАСПИСАНИЯ` | `ScheduleService.schedule`, `ScheduleService.publicSlots`, `ScheduleServlet.doGet` | слоты врача и свободные будущие окна |
| `// ГЕНЕРАЦИЯ РАСПИСАНИЯ` | `ScheduleService.generate`, `ScheduleServlet.doPost`, `AdminServlet.handleDoctors` | создаёт слоты на дату и интервал |
| `// УДАЛЕНИЕ СЛОТА` | `ScheduleService.delete`, `AdminServlet.handleDoctors` | удаляет только свободный слот |
| `// ЗАПИСЬ К ВРАЧУ` | `AppointmentService.book`, `AppointmentServlet.doPost` | атомарно занимает слот и создаёт `BOOKED` |
| `// ОТМЕНА ПРИЁМА` | `AppointmentService.cancel`, `AppointmentServlet.doPost`, `AdminServlet.doPost` | статус `CANCELLED` и освобождение слота |
| `// ЗАВЕРШЕНИЕ ПРИЁМА` | `AppointmentService.complete`, `AppointmentServlet.doPost` | статус `COMPLETED` после окончания приёма |
| `// ПРОСМОТР ПРИЁМОВ` | `AppointmentService.listByClient/listByDoctor/listAll`, `AppointmentServlet.showList`, `AdminServlet.doGet` | списки приёмов клиента, врача и всех записей |
| `// СТАТИСТИКА АДМИНИСТРАТОРА` | `AdminService.stats` | COUNT-сводка по пяти таблицам |

## Другие метки

| Метка | Где встречается |
|---|---|
| `// Сервлет:` | `HomeServlet`, `AuthServlet`, `DoctorServlet`, `ScheduleServlet`, `AppointmentServlet`, `AdminServlet` |
| `// Сервис:` | `AuthService`, `DoctorService`, `ScheduleService`, `AppointmentService`, `AdminService` |
| `// Слой данных:` | комментарии в `Db` о JDBC и транзакциях |
| `<!-- ... -->` | JSP-формы и разделы страниц |

## Пример поиска

```text
Ctrl+Shift+F → ЗАПИСЬ К ВРАЧУ
```

Находятся:

- `AppointmentService.book` — бизнес-правила и транзакция;
- `AppointmentServlet.doPost` — обработка формы;
- `doctor.jsp` — форма записи;
- JSP-комментарий «ЗАПИСЬ К ВРАЧУ».

Аналогично ищутся остальные процессы и комментарии «Сервлет», «Сервис», «Слой данных».
