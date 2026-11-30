<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Журнал изменений | Автосервис</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/catalog.css">
</head>
<body>
<nav><a href="${pageContext.request.contextPath}/cars">Автомобили</a> <a href="${pageContext.request.contextPath}/repairs">Заявки на ремонт</a></nav>
<main>
    <h1>Журнал изменений</h1>
    <p>Последние 100 изменений.</p>
    <c:if test="${empty events}"><p>Изменений пока нет.</p></c:if>
    <div class="table"><table>
        <thead><tr><th>Время</th><th>Операция</th><th>Сущность</th><th>ID</th><th>Данные</th></tr></thead>
        <tbody>
            <c:forEach var="event" items="${events}">
                <tr>
                    <td><c:out value="${event.at}"/></td>
                    <td><c:out value="${event.operation}"/></td>
                    <td><c:out value="${event.type}"/></td>
                    <td><c:out value="${event.id}"/></td>
                    <td><pre><c:out value="${event.details}"/></pre></td>
                </tr>
            </c:forEach>
        </tbody>
    </table></div>
</main>
</body>
</html>
