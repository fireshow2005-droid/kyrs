<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- [JSP] doctors.jsp — каталог врачей --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Врачи — МедЗапись</title>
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
            <a href="${ctx}/doctors">Врачи</a>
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

<main>
    <section class="section search-section" id="search">
        <div class="container">
            <div class="section-head">
                <h1>Найдите своего врача</h1>
                <p>Введите фамилию или имя — покажем подходящих специалистов и их свободное время.</p>
            </div>

            <form class="search-form lab-search" method="get" action="${ctx}/doctors">
                <div class="field">
                    <label for="doctorQuery">Имя или фамилия врача</label>
                    <input id="doctorQuery" name="q" type="search" value="<c:out value='${q}'/>"
                           placeholder="Например, Иванова">
                </div>
                <button class="btn btn-primary" type="submit">Найти</button>
            </form>

            <div class="doctor-grid">
                <c:choose>
                    <c:when test="${empty doctors}">
                        <p class="empty-state">Врачи не найдены. Попробуйте изменить запрос.</p>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${doctors}" var="doctor">
                            <article class="doctor-card">
                                <div class="doctor-card-top">
                                    <c:choose>
                                        <c:when test="${not empty doctor.photoUrl}">
                                            <a class="doctor-photo-link" href="${ctx}/doctors?id=${doctor.id}" aria-label="Открыть карточку врача <c:out value='${doctor.fullName}'/>">
                                                <img class="doctor-photo" src="${ctx}${doctor.photoUrl}" alt="<c:out value='${doctor.fullName}'/>" loading="lazy">
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="doctor-avatar" aria-hidden="true"><c:out value="${fn:substring(doctor.fullName, 0, 1)}"/></div>
                                        </c:otherwise>
                                    </c:choose>
                                    <div>
                                        <h3><c:out value="${doctor.fullName}"/></h3>
                                        <p class="doctor-specialty"><c:out value="${doctor.specialtyName}"/></p>
                                    </div>
                                </div>
                                <div class="doctor-meta">
                                    <span class="meta-pill">Стаж <c:out value="${doctor.experienceYears}"/> лет</span>
                                </div>
                                <p class="doctor-bio"><c:out value="${doctor.bio}"/></p>
                                <div class="doctor-card-actions">
                                    <a class="btn btn-primary" href="${ctx}/doctors?id=${doctor.id}">Открыть карточку</a>
                                </div>
                            </article>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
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
