<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- [JSP] doctor-appointments.jsp — приёмы врача --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Приёмы врача — МедЗапись</title>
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
            <a href="${ctx}/doctor/schedule">Расписание</a>
            <a class="is-active" href="${ctx}/appointments">Приёмы</a>
        </nav>
    </div>
</header>

<main class="container dashboard-main">
    <div class="cabinet-page-head">
        <h1>Приёмы</h1>
        <p>Завершайте приёмы после окончания и отменяйте записи с указанием причины.</p>
    </div>

    <c:if test="${param.ok == 'completed'}">
        <p class="form-alert is-success lab-alert">Приём завершён.</p>
    </c:if>
    <c:if test="${param.ok == 'cancelled'}">
        <p class="form-alert is-success lab-alert">Приём отменён.</p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="form-alert lab-alert"><c:out value="${error}"/></p>
    </c:if>

    <section class="panel panel-wide">
        <div class="panel-heading">
            <div>
                <h2>Мои приёмы</h2>
                <p>Записи клиентов на ваши слоты.</p>
            </div>
            <a class="btn btn-ghost btn-small" href="${ctx}/doctor/schedule">К расписанию</a>
        </div>

        <c:choose>
            <c:when test="${empty appointments}">
                <p class="empty-state">Приёмов пока нет.</p>
            </c:when>
            <c:otherwise>
                <!-- ПРОСМОТР ПРИЁМОВ; ОТМЕНА ПРИЁМА; ЗАВЕРШЕНИЕ ПРИЁМА -->
                <div class="appointment-list">
                    <c:forEach items="${appointments}" var="a">
                        <article class="appointment-card">
                            <div class="appointment-main">
                                <div class="appointment-time">
                                    <strong><c:out value="${fn:substring(a.startsAt, 0, 10)}"/></strong>
                                    <span><c:out value="${fn:substring(a.startsAt, 11, 16)}"/>–<c:out value="${fn:substring(a.endsAt, 11, 16)}"/></span>
                                </div>
                                <div>
                                    <h3><c:out value="${a.clientName}"/></h3>
                                    <p>Пациент</p>
                                </div>
                            </div>
                            <c:choose>
                                <c:when test="${a.status == 'BOOKED'}"><span class="status-badge status-booked">Запланирован</span></c:when>
                                <c:when test="${a.status == 'CANCELLED'}"><span class="status-badge status-cancelled">Отменён</span></c:when>
                                <c:otherwise><span class="status-badge status-completed">Завершён</span></c:otherwise>
                            </c:choose>
                            <div class="appointment-actions">
                                <c:if test="${not empty a.cancelReason}">
                                    <span class="appointment-note">Причина: <c:out value="${a.cancelReason}"/></span>
                                </c:if>
                                <c:if test="${a.status == 'BOOKED'}">
                                    <form class="lab-action-form cancel-form" method="post" action="${ctx}/appointments">
                                        <input type="hidden" name="action" value="cancel">
                                        <input type="hidden" name="id" value="${a.id}">
                                        <input class="lab-reason" name="reason" placeholder="Причина отмены">
                                        <button class="btn btn-ghost btn-small" type="submit">Отменить</button>
                                    </form>
                                    <form class="lab-action-form" method="post" action="${ctx}/appointments">
                                        <input type="hidden" name="action" value="complete">
                                        <input type="hidden" name="id" value="${a.id}">
                                        <button class="btn btn-primary btn-small" type="submit">Завершить</button>
                                    </form>
                                </c:if>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<script src="${ctx}/js/app.js"></script>
</body>
</html>
