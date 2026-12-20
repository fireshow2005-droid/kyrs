<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- [JSP] doctor.jsp — карточка врача --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${doctor.fullName}"/> — МедЗапись</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <link rel="stylesheet" href="${ctx}/css/clinical-calm.css">
    <link rel="stylesheet" href="${ctx}/css/lab.css">
</head>
<body>
<header class="site-header">
    <div class="container header-inner">
        <a class="brand" href="${ctx}/">
            <span class="brand-mark" aria-hidden="true"></span>
            <span>МедЗапись<small>онлайн-запись к врачу</small></span>
        </a>
        <nav class="nav" aria-label="Основная навигация">
            <a href="${ctx}/doctors">Все врачи</a>
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <a class="btn btn-ghost" href="${ctx}/auth/login">Войти</a>
                    <a class="btn btn-primary" href="${ctx}/auth/register">Регистрация</a>
                </c:when>
                <c:otherwise>
                    <c:choose>
                        <c:when test="${sessionScope.user.role == 'ADMIN'}"><a href="${ctx}/admin">Панель администратора</a></c:when>
                        <c:otherwise><a href="${ctx}/appointments">Мои приёмы</a></c:otherwise>
                    </c:choose>
                    <a class="btn btn-ghost" href="${ctx}/auth/logout">Выйти</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<main class="container doctor-page">
    <a class="back-link" href="${ctx}/doctors">← Все врачи</a>

    <section class="doctor-profile-card">
        <c:choose>
            <c:when test="${not empty doctor.photoUrl}">
                <img class="profile-photo" src="${ctx}${doctor.photoUrl}" alt="<c:out value='${doctor.fullName}'/>">
            </c:when>
            <c:otherwise>
                <div class="profile-avatar" aria-hidden="true"><c:out value="${fn:substring(doctor.fullName, 0, 1)}"/></div>
            </c:otherwise>
        </c:choose>
        <div>
            <h1><c:out value="${doctor.fullName}"/></h1>
            <p class="doctor-profile-bio"><c:out value="${doctor.bio}"/></p>
            <div class="profile-stats">
                <div>
                    <strong><c:out value="${doctor.specialtyName}"/></strong>
                    <span>Специальность</span>
                </div>
                <div>
                    <strong><c:out value="${doctor.experienceYears}"/> лет</strong>
                    <span>Стаж</span>
                </div>
            </div>
        </div>
    </section>

    <section class="section doctor-slots-panel">
        <div class="section-head">
            <h2>Свободное время</h2>
            <p>Выберите удобный день и нажмите на свободное время, чтобы записаться.</p>
        </div>

        <c:choose>
            <c:when test="${empty slots}">
                <p class="empty-state">Свободных слотов пока нет.</p>
            </c:when>
            <c:otherwise>
                <div class="slot-list">
                    <c:forEach items="${slots}" var="slot">
                        <c:choose>
                            <c:when test="${sessionScope.user.role == 'CLIENT'}">
                                <!-- ЗАПИСЬ К ВРАЧУ -->
                                <form class="lab-slot-form" method="post" action="${ctx}/appointments">
                                    <input type="hidden" name="action" value="book">
                                    <input type="hidden" name="slotId" value="${slot.id}">
                                    <button class="slot-button" type="submit" title="Записаться на <c:out value='${slot.startsAt}'/>">
                                        <span><c:out value="${fn:substring(slot.startsAt, 11, 16)}"/></span>
                                        <small><c:out value="${fn:substring(slot.startsAt, 0, 10)}"/></small>
                                    </button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <span class="slot-button lab-slot-static" aria-disabled="true">
                                    <span><c:out value="${fn:substring(slot.startsAt, 11, 16)}"/></span>
                                    <small><c:out value="${fn:substring(slot.startsAt, 0, 10)}"/></small>
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                </div>

                <c:if test="${empty sessionScope.user}">
                    <div class="lab-page-actions">
                        <a class="btn btn-primary" href="${ctx}/auth/login">Войти и записаться</a>
                    </div>
                </c:if>
                <c:if test="${sessionScope.user.role == 'DOCTOR'}">
                    <p class="slot-note">Запись доступна только клиентам.</p>
                </c:if>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<footer class="site-footer">
    <div class="container footer-inner">
        <span>МедЗапись · курсовой проект</span>
        <span>Java · Servlet · JSP · MySQL</span>
    </div>
</footer>
</body>
</html>
