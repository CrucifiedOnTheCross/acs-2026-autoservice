<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8"/>
    <xsl:template match="/">
        <html lang="ru">
            <head>
                <meta charset="UTF-8"/>
                <title>Автосервис</title>
                <link rel="stylesheet" href="/autoservice/catalog.css"/>
            </head>
            <body>
                <nav>
                    <a href="/autoservice/api/cars">Автомобили</a>
                    <a href="/autoservice/api/repairs">Заявки на ремонт</a>
                    <a href="/autoservice/cars">Управление каталогом</a>
                </nav>
                <main><xsl:apply-templates/></main>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="cars">
        <h1>Автомобили</h1>
        <xsl:if test="not(car)"><p>Записей пока нет.</p></xsl:if>
        <ul><xsl:for-each select="car">
            <li><a href="/autoservice/api/cars/{id}">
                <xsl:value-of select="plate"/><xsl:text> · </xsl:text><xsl:value-of select="make"/>
                <xsl:text> </xsl:text><xsl:value-of select="model"/>
            </a></li>
        </xsl:for-each></ul>
    </xsl:template>

    <xsl:template match="repairs">
        <h1>Заявки на ремонт</h1>
        <xsl:if test="not(repair)"><p>Записей пока нет.</p></xsl:if>
        <ul><xsl:for-each select="repair">
            <li><a href="/autoservice/api/repairs/{id}"><xsl:value-of select="title"/></a></li>
        </xsl:for-each></ul>
    </xsl:template>

    <xsl:template match="car">
        <h1><xsl:value-of select="plate"/></h1>
        <dl>
            <dt>Марка</dt><dd><xsl:value-of select="make"/></dd>
            <dt>Модель</dt><dd><xsl:value-of select="model"/></dd>
            <dt>Владелец</dt><dd><xsl:value-of select="ownerName"/></dd>
        </dl>
    </xsl:template>

    <xsl:template match="repair">
        <h1><xsl:value-of select="title"/></h1>
        <dl>
            <dt>Автомобиль</dt><dd><a href="/autoservice/api/cars/{carId}">Карточка автомобиля № <xsl:value-of select="carId"/></a></dd>
            <dt>Описание</dt><dd><xsl:value-of select="description"/></dd>
            <dt>Статус</dt><dd><xsl:choose>
                <xsl:when test="status = 'NEW'">Новая</xsl:when>
                <xsl:when test="status = 'IN_PROGRESS'">В работе</xsl:when>
                <xsl:when test="status = 'COMPLETED'">Завершена</xsl:when>
                <xsl:otherwise><xsl:value-of select="status"/></xsl:otherwise>
            </xsl:choose></dd>
        </dl>
    </xsl:template>

    <xsl:template match="error">
        <h1>Ошибка <xsl:value-of select="status"/></h1>
        <p><xsl:value-of select="message"/></p>
    </xsl:template>
</xsl:stylesheet>
