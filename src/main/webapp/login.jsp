<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- [JSP] login.jsp — вход --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Вход — МедЗапись</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <link rel="stylesheet" href="${ctx}/css/clinical-calm.css">
    <link rel="stylesheet" href="${ctx}/css/lab.css">
</head>
<body class="auth-page">
<main class="auth-shell">
    <section class="auth-brand">
        <a class="brand" href="${ctx}/">
            <span class="brand-mark" aria-hidden="true"></span>
            <span>МедЗапись<small>онлайн-запись к врачу</small></span>
        </a>
        <div class="auth-brand-copy">
            <h2>Ваш кабинет всегда под рукой</h2>
            <p>Войдите, чтобы управлять записями и расписанием.</p>
            <ul class="auth-points">
                <li>Только свои приёмы</li>
                <li>Свободные окна врачей</li>
                <li>Простая отмена записи</li>
            </ul>
        </div>
        <div class="auth-brand-foot">Курсовой проект · 2026</div>
    </section>

    <section class="auth-card">
        <h1>С возвращением</h1>
        <p class="auth-subtitle">Введите email и пароль от вашего аккаунта.</p>

        <c:if test="${param.registered == '1'}">
            <p class="form-alert is-success lab-alert">Регистрация выполнена. Войдите.</p>
        </c:if>
        <c:if test="${not empty error}">
            <p class="form-alert lab-alert"><c:out value="${error}"/></p>
        </c:if>

        <!-- ВХОД В СИСТЕМУ -->
        <form class="form" method="post" action="${ctx}/auth/login">
            <div class="field">
                <label for="email">Email</label>
                <input id="email" name="email" type="email" autocomplete="email"
                       value="<c:out value='${email}'/>" placeholder="name@example.ru" required>
            </div>
            <div class="field">
                <label for="password">Пароль</label>
                <input id="password" name="password" type="password" autocomplete="current-password"
                       placeholder="Введите пароль" required>
            </div>
            <button class="btn btn-primary btn-block auth-submit" type="submit">Войти</button>
        </form>

        <p class="auth-switch">Нет аккаунта? <a href="${ctx}/auth/register">Зарегистрироваться</a></p>

        <div class="demo-accounts">
            <p>Демо-доступ</p>
            <div class="demo-buttons">
                <button type="button" data-demo-email="client@lab.ru" data-demo-password="client123">Клиент</button>
                <button type="button" data-demo-email="doctor@lab.ru" data-demo-password="doctor123">Врач</button>
                <button type="button" data-demo-email="admin@lab.ru" data-demo-password="admin123">Админ</button>
            </div>
        </div>
    </section>
</main>
<script src="${ctx}/js/demo-login.js"></script>
</body>
</html>
