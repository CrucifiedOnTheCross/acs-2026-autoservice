<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Автомобили | Автосервис</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/catalog.css">
</head>
<body>
<nav><a href="${pageContext.request.contextPath}/cars">Автомобили</a> <a href="${pageContext.request.contextPath}/repairs">Заявки на ремонт</a></nav>
<main>
    <h1>Автомобили</h1>
    <a href="?action=new">Добавить</a>
    <c:if test="${empty items}"><p>Записей пока нет.</p></c:if>
    <div class="table"><table>
        <thead><tr><th scope="col">Госномер</th><th scope="col">Марка</th><th scope="col">Модель</th><th scope="col">Владелец</th><th scope="col">Действия</th></tr></thead>
        <tbody>
        <c:forEach var="item" items="${items}">
            <tr>
                <td><c:out value="${item.plate}"/></td>
                <td><c:out value="${item.make}"/></td>
                <td><c:out value="${item.model}"/></td>
                <td><c:out value="${item.ownerName}"/></td>
                <td class="actions"><a href="?action=edit&amp;id=${item.id}">Изменить</a>
                    <form method="post" action="${pageContext.request.contextPath}/cars">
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
