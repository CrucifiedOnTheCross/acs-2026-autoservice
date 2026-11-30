<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Заявка на ремонт | Автосервис</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/catalog.css">
</head>
<body>
<nav><a href="${pageContext.request.contextPath}/cars">Автомобили</a> <a href="${pageContext.request.contextPath}/repairs">Заявки на ремонт</a></nav>
<main>
    <h1>Заявка на ремонт</h1>
    <form method="post" action="${pageContext.request.contextPath}/repairs">
        <input type="hidden" name="id" value="${item.id}">
        <label>Автомобиль
            <select name="carId" required>
                <option value="">Выберите автомобиль</option>
                <c:forEach var="car" items="${cars}">
                    <option value="${car.id}" ${item.carId eq car.id ? 'selected' : ''}><c:out value="${car.plate}"/> · <c:out value="${car.make}"/> <c:out value="${car.model}"/></option>
                </c:forEach>
            </select>
        </label>
        <label>Работа
            <input name="title" required maxlength="120" value="<c:out value="${item.title}"/>">
        </label>
        <label>Описание
            <textarea name="description" rows="4" required maxlength="1000"><c:out value="${item.description}"/></textarea>
        </label>
        <label>Статус
            <select name="status" required>
                <c:forEach var="status" items="${statuses}">
                    <option value="${status}" ${item.status eq status ? 'selected' : ''}>${status.label}</option>
                </c:forEach>
            </select>
        </label>
        <button>Сохранить</button>
        <a href="${pageContext.request.contextPath}/repairs">Отмена</a>
    </form>
</main>
</body>
</html>
