<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- [JSP] doctor-schedule.jsp — расписание врача --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Расписание — МедЗапись</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <link rel="stylesheet" href="${ctx}/css/clinical-calm.css">
    <link rel="stylesheet" href="${ctx}/css/lab.css">
</head>
<body class="dashboard-page" data-role="DOCTOR">
<header class="dashboard-header">
    <div class="container header-inner">
        <a class="brand" href="${ctx}/doctor/schedule">
            <span class="brand-mark" aria-hidden="true"></span>
            <span>МедЗапись<small>кабинет врача</small></span>
        </a>
        <div class="dashboard-user">
            <span>Вы вошли как <strong><c:out value="${sessionScope.user.fullName}"/></strong></span>
            <a class="btn btn-ghost" href="${ctx}/auth/logout">Выйти</a>
        </div>
    </div>
    <div class="container cabinet-nav-wrap">
        <nav class="cabinet-nav" aria-label="Кабинет врача">
            <a class="is-active" href="${ctx}/doctor/schedule">Расписание</a>
            <a href="${ctx}/appointments">Приёмы</a>
        </nav>
    </div>
</header>

<main class="container dashboard-main">
    <div class="cabinet-page-head">
        <h1>Расписание</h1>
        <p>Создавайте свободные слоты на будущие даты — клиенты увидят их в карточке врача.</p>
    </div>

    <c:if test="${not empty message}">
        <p class="form-alert is-success lab-alert"><c:out value="${message}"/></p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="form-alert lab-alert"><c:out value="${error}"/></p>
    </c:if>

    <section class="panel panel-wide schedule-panel">
        <div class="panel-heading">
            <div>
                <h2>Свободные слоты</h2>
                <p>Укажите дату, интервал и длительность одного приёма. Уже существующие слоты не дублируются.</p>
            </div>
            <a class="btn btn-ghost btn-small" href="${ctx}/doctors?id=${sessionScope.user.id}" target="_blank" rel="noopener">Публичная карточка</a>
        </div>

        <!-- ГЕНЕРАЦИЯ РАСПИСАНИЯ -->
        <form class="schedule-form" method="post" action="${ctx}/doctor/schedule">
            <div class="field">
                <label for="slotDate">Дата</label>
                <input id="slotDate" name="date" type="date" required>
            </div>
            <div class="field">
                <label for="slotStart">Начало</label>
                <input id="slotStart" name="start" type="time" value="09:00" required>
            </div>
            <div class="field">
                <label for="slotEnd">Окончание</label>
                <input id="slotEnd" name="end" type="time" value="12:00" required>
            </div>
            <div class="field">
                <label for="slotMinutes">Длительность</label>
                <select id="slotMinutes" name="minutes">
                    <option value="15">15 минут</option>
                    <option value="20">20 минут</option>
                    <option value="30" selected>30 минут</option>
                    <option value="45">45 минут</option>
                    <option value="60">60 минут</option>
                </select>
            </div>
            <button class="btn btn-primary" type="submit">Создать слоты</button>
        </form>

        <c:choose>
            <c:when test="${empty slots}">
                <p class="empty-state lab-section-gap">Слотов пока нет.</p>
            </c:when>
            <c:otherwise>
                <div class="schedule-list">
                    <c:forEach items="${slots}" var="slot">
                        <div class="schedule-item">
                            <div class="schedule-time">
                                <strong><c:out value="${fn:substring(slot.startsAt, 0, 10)}"/></strong>
                                <span><c:out value="${fn:substring(slot.startsAt, 11, 16)}"/>–<c:out value="${fn:substring(slot.endsAt, 11, 16)}"/></span>
                            </div>
                            <c:choose>
                                <c:when test="${slot.booked}"><span class="badge badge-muted">Занят</span></c:when>
                                <c:otherwise><span class="badge badge-success">Свободен</span></c:otherwise>
                            </c:choose>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
