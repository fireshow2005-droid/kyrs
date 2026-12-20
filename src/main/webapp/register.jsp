<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- [JSP] register.jsp — регистрация --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Регистрация — МедЗапись</title>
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
            <h2>Начните с удобной записи</h2>
            <p>Создайте аккаунт клиента, выберите врача и свободное время.</p>
            <ul class="auth-points">
                <li>Быстрая регистрация</li>
                <li>Свои приёмы в одном месте</li>
                <li>Отмена без звонков</li>
            </ul>
        </div>
        <div class="auth-brand-foot">Курсовой проект · 2026</div>
    </section>

    <section class="auth-card">
        <h1>Регистрация</h1>
        <p class="auth-subtitle">Заполните данные, чтобы начать пользоваться записью.</p>

        <c:if test="${not empty error}">
            <p class="form-alert lab-alert"><c:out value="${error}"/></p>
        </c:if>

        <!-- РЕГИСТРАЦИЯ КЛИЕНТА -->
        <form class="form" method="post" action="${ctx}/auth/register">
            <div class="field">
                <label for="fullName">ФИО</label>
                <input id="fullName" name="fullName" autocomplete="name"
                       value="<c:out value='${fullName}'/>" placeholder="Иванов Иван Иванович" required>
            </div>
            <div class="field-row">
                <div class="field">
                    <label for="phone">Телефон</label>
                    <input id="phone" name="phone" autocomplete="tel"
                           value="<c:out value='${phone}'/>" placeholder="+7 900 000-00-00" required>
                </div>
                <div class="field">
                    <label for="email">Email</label>
                    <input id="email" name="email" type="email" autocomplete="email"
                           value="<c:out value='${email}'/>" placeholder="name@example.ru" required>
                </div>
            </div>
            <div class="field">
                <label for="password">Пароль</label>
                <input id="password" name="password" type="password" autocomplete="new-password"
                       minlength="8" placeholder="Не менее 8 символов" required>
                <p class="field-hint">Минимум 8 символов.</p>
            </div>
            <button class="btn btn-primary btn-block auth-submit" type="submit">Зарегистрироваться</button>
        </form>

        <p class="auth-switch">Уже есть аккаунт? <a href="${ctx}/auth/login">Войти</a></p>
    </section>
</main>
</body>
</html>
