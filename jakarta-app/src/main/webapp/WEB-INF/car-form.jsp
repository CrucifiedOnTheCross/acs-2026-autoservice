<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Автомобиль | Автосервис</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/catalog.css">
</head>
<body>
<nav><a href="${pageContext.request.contextPath}/cars">Автомобили</a> <a href="${pageContext.request.contextPath}/repairs">Заявки на ремонт</a></nav>
<main>
    <h1>Автомобиль</h1>
    <form method="post" action="${pageContext.request.contextPath}/cars">
        <input type="hidden" name="id" value="${item.id}">
        <label>Госномер
            <input name="plate" required maxlength="20" value="<c:out value="${item.plate}"/>">
        </label>
        <label>Марка
            <input name="make" required maxlength="80" value="<c:out value="${item.make}"/>">
        </label>
        <label>Модель
            <input name="model" required maxlength="80" value="<c:out value="${item.model}"/>">
        </label>
        <label>Владелец
            <input name="ownerName" required maxlength="120" value="<c:out value="${item.ownerName}"/>">
        </label>
        <button>Сохранить</button>
        <a href="${pageContext.request.contextPath}/cars">Отмена</a>
    </form>
</main>
</body>
</html>
