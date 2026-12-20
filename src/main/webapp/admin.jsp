<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- [JSP] admin.jsp — панель администратора --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Панель администратора — МедЗапись</title>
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
            <a class="is-active" href="${ctx}/admin">Обзор</a>
            <a href="${ctx}/admin/doctors">Врачи</a>
            <a href="${ctx}/admin/appointments">Приёмы</a>
        </nav>
    </div>
</header>

<main class="container dashboard-main">
    <section class="welcome-card">
        <span class="role-chip">Администратор</span>
        <h1>Здравствуйте, <span><c:out value="${sessionScope.user.fullName}"/></span></h1>
        <p>Управляйте врачами, специальностями и расписанием, следите за всеми приёмами клиники.</p>
        <div class="status-line">Сессия активна. Доступ проверен по роли.</div>
        <div class="overview-actions">
            <a class="btn btn-primary" href="${ctx}/admin/doctors">Управление врачами</a>
            <a class="btn btn-ghost" href="${ctx}/admin/appointments">Все приёмы</a>
        </div>
    </section>

    <section class="panel panel-wide">
        <div class="panel-heading">
            <div>
                <h2>Статистика клиники</h2>
                <p>Данные по пользователям, расписанию и приёмам.</p>
            </div>
        </div>
        <div class="stats-grid">
            <div class="stat-card"><strong class="stat-value">${stats.users}</strong><span class="stat-label">Пользователи</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.doctors}</strong><span class="stat-label">Врачи</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.clients}</strong><span class="stat-label">Клиенты</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.specialties}</strong><span class="stat-label">Специальности</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.slots}</strong><span class="stat-label">Слоты</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.appointments}</strong><span class="stat-label">Всего приёмов</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.booked}</strong><span class="stat-label">Запланировано</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.completed}</strong><span class="stat-label">Завершено</span></div>
            <div class="stat-card"><strong class="stat-value">${stats.cancelled}</strong><span class="stat-label">Отменено</span></div>
        </div>
    </section>

    <div class="overview-grid">
        <section class="panel">
            <h2>Всё для управления клиникой</h2>
            <p>Администратору доступны все основные действия проекта.</p>
            <div class="overview-links">
                <a href="${ctx}/admin/doctors">Добавлять специальности и врачей</a>
                <a href="${ctx}/admin/doctors">Редактировать карточки и фото врачей</a>
                <a href="${ctx}/admin/doctors">Управлять расписанием любого врача</a>
                <a href="${ctx}/admin/appointments">Смотреть и отменять все приёмы</a>
            </div>
        </section>

        <section class="panel">
            <h2>Быстрые действия</h2>
            <p>Переход к основным разделам панели.</p>
            <div class="overview-links">
                <a href="${ctx}/admin/doctors">Добавить врача</a>
                <a href="${ctx}/admin/appointments">Открыть все приёмы</a>
                <a href="${ctx}/doctors" target="_blank" rel="noopener">Публичный каталог врачей</a>
            </div>
        </section>
    </div>
</main>
</body>
</html>
