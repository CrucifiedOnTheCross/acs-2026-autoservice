<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Заявки на ремонт | Автосервис</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/catalog.css">
</head>
<body>
<nav><a href="${pageContext.request.contextPath}/cars">Автомобили</a> <a href="${pageContext.request.contextPath}/repairs">Заявки на ремонт</a></nav>
<main>
    <h1>Заявки на ремонт</h1>
    <a href="?action=new">Добавить</a>
    <c:if test="${empty items}"><p>Записей пока нет.</p></c:if>
    <div class="table"><table>
        <thead><tr><th scope="col">Автомобиль</th><th scope="col">Работа</th><th scope="col">Описание</th><th scope="col">Статус</th><th scope="col">Действия</th></tr></thead>
        <tbody>
        <c:forEach var="item" items="${items}">
            <tr>
                <td><c:out value="${item.car.plate}"/></td>
                <td><c:out value="${item.title}"/></td>
                <td><c:out value="${item.description}"/></td>
                <td><c:out value="${item.status.label}"/></td>
                <td class="actions"><a href="?action=edit&amp;id=${item.id}">Изменить</a>
                    <form method="post" action="${pageContext.request.contextPath}/repairs">
                        <input type="hidden" name="id" value="${item.id}">
                        <button name="action" value="delete">Удалить</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table></div>
</main>
</body>
</html>
