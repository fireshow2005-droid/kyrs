<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- [JSP] admin-doctors.jsp — врачи, специальности и расписание --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Врачи и расписание — МедЗапись</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <link rel="stylesheet" href="${ctx}/css/clinical-calm.css">
    <link rel="stylesheet" href="${ctx}/css/lab.css">
</head>
<body class="dashboard-page" data-role="ADMIN">
<header class="dashboard-header">
    <div class="container header-inner">
        <a class="brand" href="${ctx}/admin">
            <span class="brand-mark" aria-hidden="true"></span>
            <span>МедЗапись<small>панель администратора</small></span>
        </a>
        <div class="dashboard-user">
            <span>Вы вошли как <strong><c:out value="${sessionScope.user.fullName}"/></strong></span>
            <a class="btn btn-ghost" href="${ctx}/auth/logout">Выйти</a>
        </div>
    </div>
    <div class="container cabinet-nav-wrap">
        <nav class="cabinet-nav" aria-label="Панель администратора">
            <a href="${ctx}/admin">Обзор</a>
            <a class="is-active" href="${ctx}/admin/doctors">Врачи</a>
            <a href="${ctx}/admin/appointments">Приёмы</a>
        </nav>
    </div>
</header>

<main class="container dashboard-main">
    <div class="cabinet-page-head">
        <h1>Врачи и расписание</h1>
        <p>Добавляйте специальности и врачей, редактируйте карточки и управляйте расписанием любого специалиста.</p>
    </div>

    <c:if test="${param.ok == 'specialty'}"><p class="form-alert is-success lab-alert">Специальность добавлена.</p></c:if>
    <c:if test="${param.ok == 'doctor'}"><p class="form-alert is-success lab-alert">Врач добавлен.</p></c:if>
    <c:if test="${param.ok == 'updated'}"><p class="form-alert is-success lab-alert">Карточка врача обновлена.</p></c:if>
    <c:if test="${param.ok == 'slots'}"><p class="form-alert is-success lab-alert">Слоты созданы: <c:out value="${param.created}"/></p></c:if>
    <c:if test="${param.ok == 'slotDeleted'}"><p class="form-alert is-success lab-alert">Слот удалён.</p></c:if>
    <c:if test="${not empty error}"><p class="form-alert lab-alert"><c:out value="${error}"/></p></c:if>

    <div class="admin-forms">
        <!-- УПРАВЛЕНИЕ СПЕЦИАЛЬНОСТЯМИ -->
        <section class="panel">
            <h2>Новая специальность</h2>
            <p>Справочник используется при создании врача и в каталоге.</p>
            <form class="form" method="post" action="${ctx}/admin/doctors">
                <input type="hidden" name="action" value="createSpecialty">
                <div class="field">
                    <label for="specialtyName">Название</label>
                    <input id="specialtyName" name="name" type="text" placeholder="Например, Офтальмолог" required>
                </div>
                <button class="btn btn-ghost" type="submit">Добавить специальность</button>
            </form>
            <div class="specialty-cloud">
                <c:forEach items="${specialties}" var="s"><span class="specialty-chip"><c:out value="${s.name}"/></span></c:forEach>
            </div>
        </section>

        <!-- СОЗДАНИЕ ВРАЧА -->
        <section class="panel">
            <h2>Новый врач</h2>
            <p>После создания врач сможет войти и опубликовать расписание.</p>
            <form class="form" method="post" action="${ctx}/admin/doctors">
                <input type="hidden" name="action" value="createDoctor">
                <div class="form-grid">
                    <div class="field">
                        <label for="doctorFullName">ФИО</label>
                        <input id="doctorFullName" name="fullName" type="text" placeholder="Иванова Анна Сергеевна" required>
                    </div>
                    <div class="field">
                        <label for="doctorSpecialty">Специальность</label>
                        <select id="doctorSpecialty" name="specialtyId" required>
                            <option value="">Выберите специальность</option>
                            <c:forEach items="${specialties}" var="s"><option value="${s.id}"><c:out value="${s.name}"/></option></c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="doctorEmail">Email</label>
                        <input id="doctorEmail" name="email" type="email" placeholder="doctor@lab.ru" required>
                    </div>
                    <div class="field">
                        <label for="doctorPhone">Телефон</label>
                        <input id="doctorPhone" name="phone" type="tel" placeholder="+7 900 000-00-00" required>
                    </div>
                    <div class="field">
                        <label for="doctorPassword">Пароль</label>
                        <input id="doctorPassword" name="password" type="password" minlength="8" placeholder="Не менее 8 символов" required>
                    </div>
                    <div class="field">
                        <label for="doctorExperience">Стаж, лет</label>
                        <input id="doctorExperience" name="experienceYears" type="number" min="0" max="60" value="5" required>
                    </div>
                </div>
                <div class="field">
                    <label for="doctorBio">Описание</label>
                    <textarea id="doctorBio" name="bio" rows="3" maxlength="1000" placeholder="Опыт и направления работы"></textarea>
                </div>
                <div class="field">
                    <label for="doctorPhoto">Фото врача (путь на сайте)</label>
                    <input id="doctorPhoto" name="photoUrl" type="text" placeholder="/images/doctors/doctor-1.jpg">
                    <p class="field-hint">Например: /images/doctors/doctor-1.jpg, doctor-2.jpg или doctor-3.jpg.</p>
                </div>
                <button class="btn btn-primary" type="submit">Добавить врача</button>
            </form>
        </section>
    </div>

    <c:if test="${not empty editDoctor}">
        <section class="panel panel-wide">
            <div class="panel-heading">
                <div>
                    <h2>Редактирование врача</h2>
                    <p><c:out value="${editDoctor.fullName}"/></p>
                </div>
                <a class="btn btn-ghost btn-small" href="${ctx}/admin/doctors">Отмена</a>
            </div>
            <form class="form" method="post" action="${ctx}/admin/doctors">
                <input type="hidden" name="action" value="updateDoctor">
                <input type="hidden" name="doctorId" value="${editDoctor.id}">
                <div class="form-grid">
                    <div class="field">
                        <label for="editFullName">ФИО</label>
                        <input id="editFullName" name="fullName" value="<c:out value='${editDoctor.fullName}'/>" required>
                    </div>
                    <div class="field">
                        <label for="editSpecialty">Специальность</label>
                        <select id="editSpecialty" name="specialtyId" required>
                            <c:forEach items="${specialties}" var="s">
                                <option value="${s.id}" <c:if test="${editDoctor.specialtyId == s.id}">selected</c:if>><c:out value="${s.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="editPhone">Телефон</label>
                        <input id="editPhone" name="phone" value="<c:out value='${editDoctor.phone}'/>" required>
                    </div>
                    <div class="field">
                        <label for="editExperience">Стаж, лет</label>
                        <input id="editExperience" name="experienceYears" type="number" min="0" max="60" value="${editDoctor.experienceYears}" required>
                    </div>
                </div>
                <div class="field">
                    <label for="editBio">Описание</label>
                    <textarea id="editBio" name="bio" rows="3" maxlength="1000"><c:out value="${editDoctor.bio}"/></textarea>
                </div>
                <div class="field">
                    <label for="editPhoto">Фото врача (путь на сайте)</label>
                    <input id="editPhoto" name="photoUrl" value="<c:out value='${editDoctor.photoUrl}'/>" placeholder="/images/doctors/doctor-1.jpg">
                </div>
                <div class="field">
                    <label for="editActive">Статус врача</label>
                    <label class="lab-check"><input id="editActive" name="active" type="checkbox" value="1" ${editDoctor.active ? 'checked' : ''}> Активен</label>
                </div>
                <button class="btn btn-primary" type="submit">Сохранить врача</button>
            </form>
        </section>
    </c:if>

    <section class="panel panel-wide">
        <div class="panel-heading">
            <div>
                <h2>Все врачи</h2>
                <p>Нажмите «Расписание», чтобы управлять слотами выбранного врача.</p>
            </div>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr><th>Врач</th><th>Специальность</th><th>Контакты</th><th>Стаж</th><th>Статус</th><th>Действия</th></tr>
                </thead>
                <tbody>
                <c:forEach items="${doctors}" var="d">
                    <tr>
                        <td>
                            <div class="admin-doctor-cell">
                                <c:choose>
                                    <c:when test="${not empty d.photoUrl}">
                                        <img class="admin-doctor-thumb" src="${ctx}${d.photoUrl}" alt="<c:out value='${d.fullName}'/>" loading="lazy">
                                    </c:when>
                                    <c:otherwise>
                                        <span class="doctor-avatar"><c:out value="${fn:substring(d.fullName, 0, 1)}"/></span>
                                    </c:otherwise>
                                </c:choose>
                                <div><strong><c:out value="${d.fullName}"/></strong><div class="appointment-note">ID ${d.id}</div></div>
                            </div>
                        </td>
                        <td><c:out value="${d.specialtyName}"/></td>
                        <td><c:out value="${d.email}"/><br><span class="appointment-note"><c:out value="${d.phone}"/></span></td>
                        <td><c:out value="${d.experienceYears}"/> лет</td>
                        <td><c:choose><c:when test="${d.active}"><span class="badge badge-success">Активен</span></c:when><c:otherwise><span class="badge badge-muted">Отключён</span></c:otherwise></c:choose></td>
                        <td>
                            <a class="btn btn-ghost btn-small" href="${ctx}/admin/doctors?edit=${d.id}">Редактировать</a>
                            <a class="btn btn-ghost btn-small" href="${ctx}/admin/doctors?doctorId=${d.id}">Расписание</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>

    <c:if test="${not empty selectedDoctor}">
        <section class="panel panel-wide schedule-panel">
            <div class="panel-heading">
                <div>
                    <h2>Расписание: <c:out value="${selectedDoctor.fullName}"/></h2>
                    <p>Создавайте свободные слоты и удаляйте невостребованные.</p>
                </div>
                <a class="btn btn-ghost btn-small" href="${ctx}/admin/doctors">Закрыть</a>
            </div>
            <form class="schedule-form" method="post" action="${ctx}/admin/doctors">
                <input type="hidden" name="action" value="generateSlots">
                <input type="hidden" name="doctorId" value="${selectedDoctor.id}">
                <div class="field"><label for="adminSlotDate">Дата</label><input id="adminSlotDate" name="date" type="date" required></div>
                <div class="field"><label for="adminSlotStart">Начало</label><input id="adminSlotStart" name="start" type="time" value="09:00" required></div>
                <div class="field"><label for="adminSlotEnd">Окончание</label><input id="adminSlotEnd" name="end" type="time" value="12:00" required></div>
                <div class="field"><label for="adminSlotMinutes">Длительность</label><select id="adminSlotMinutes" name="minutes"><option value="15">15 минут</option><option value="20">20 минут</option><option value="30" selected>30 минут</option><option value="45">45 минут</option><option value="60">60 минут</option></select></div>
                <button class="btn btn-primary" type="submit">Создать слоты</button>
            </form>
            <div class="schedule-list">
                <c:forEach items="${slots}" var="slot">
                    <div class="schedule-item">
                        <div class="schedule-time">
                            <strong><c:out value="${fn:substring(slot.startsAt, 0, 10)}"/></strong>
                            <span><c:out value="${fn:substring(slot.startsAt, 11, 16)}"/>–<c:out value="${fn:substring(slot.endsAt, 11, 16)}"/></span>
                        </div>
                        <c:choose><c:when test="${slot.booked}"><span class="badge badge-muted">Занят</span></c:when><c:otherwise><span class="badge badge-success">Свободен</span></c:otherwise></c:choose>
                        <c:if test="${not slot.booked}">
                            <form class="lab-action-form" method="post" action="${ctx}/admin/doctors">
                                <input type="hidden" name="action" value="deleteSlot">
                                <input type="hidden" name="doctorId" value="${selectedDoctor.id}">
                                <input type="hidden" name="slotId" value="${slot.id}">
                                <button class="btn btn-ghost btn-small" type="submit">Удалить</button>
                            </form>
                        </c:if>
                    </div>
                </c:forEach>
            </div>
        </section>
    </c:if>
</main>
</body>
</html>
