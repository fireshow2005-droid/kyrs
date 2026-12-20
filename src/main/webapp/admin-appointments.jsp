<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- [JSP] admin-appointments.jsp — все приёмы клиники --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Все приёмы — МедЗапись</title>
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
            <a href="${ctx}/admin/doctors">Врачи</a>
            <a class="is-active" href="${ctx}/admin/appointments">Приёмы</a>
        </nav>
    </div>
</header>

<main class="container dashboard-main">
    <div class="cabinet-page-head">
        <h1>Все приёмы</h1>
        <p>Администратор видит записи всех клиентов и врачей и может отменить активный приём.</p>
    </div>

    <c:if test="${param.ok == 'cancelled'}"><p class="form-alert is-success lab-alert">Приём отменён администратором.</p></c:if>
    <c:if test="${not empty error}"><p class="form-alert lab-alert"><c:out value="${error}"/></p></c:if>

    <section class="panel panel-wide">
        <div class="panel-heading">
            <div>
                <h2>Записи клиники</h2>
                <p>Отмена любой активной записи с указанием причины.</p>
            </div>
            <a class="btn btn-ghost btn-small" href="${ctx}/admin">Назад в обзор</a>
        </div>

        <c:choose>
            <c:when test="${empty appointments}">
                <p class="empty-state">Приёмов пока нет.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <!-- ПРОСМОТР ПРИЁМОВ; ОТМЕНА ПРИЁМА -->
                    <table class="data-table">
                        <thead>
                        <tr><th>Дата и время</th><th>Клиент</th><th>Врач</th><th>Статус</th><th>Причина</th><th>Действие</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${appointments}" var="a">
                            <tr>
                                <td>
                                    <strong><c:out value="${fn:substring(a.startsAt, 0, 10)}"/></strong><br>
                                    <span class="appointment-note"><c:out value="${fn:substring(a.startsAt, 11, 16)}"/>–<c:out value="${fn:substring(a.endsAt, 11, 16)}"/></span>
                                </td>
                                <td><c:out value="${a.clientName}"/></td>
                                <td><c:out value="${a.doctorName}"/><br><span class="appointment-note"><c:out value="${a.specialtyName}"/></span></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${a.status == 'BOOKED'}"><span class="status-badge status-booked">Запланирован</span></c:when>
                                        <c:when test="${a.status == 'CANCELLED'}"><span class="status-badge status-cancelled">Отменён</span></c:when>
                                        <c:otherwise><span class="status-badge status-completed">Завершён</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${a.cancelReason}"/></td>
                                <td>
                                    <c:if test="${a.status == 'BOOKED'}">
                                        <form class="lab-action-form cancel-form" method="post" action="${ctx}/admin/appointments">
                                            <input type="hidden" name="action" value="cancel">
                                            <input type="hidden" name="id" value="${a.id}">
                                            <input class="lab-reason" name="reason" placeholder="Причина отмены">
                                            <button class="btn btn-ghost btn-small" type="submit">Отменить</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
