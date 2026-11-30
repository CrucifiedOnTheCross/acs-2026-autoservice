# Практические работы по архитектуре корпоративных систем

[Команды для Linux](#запуск-на-linux)

Предметная область — автосервис. Каталог хранит автомобили и заявки на ремонт. У автомобиля есть госномер, марка, модель и имя владельца. В заявке указаны автомобиль, работа, описание и статус. У одного автомобиля может быть несколько заявок. Госномер уникален. Автомобиль с заявками можно удалить после удаления связанных заявок.

## Состав комплекта

| Работа | Готовая сборка | Что демонстрирует |
|---|---|---|
| № 1 Jakarta EE | `dist/01/autoservice.war` | JPA, сессионный EJB, Servlet и JSP |
| № 2 Spring | `dist/02/autoservice-spring.jar` | Hibernate, Spring Beans, Spring MVC и Thymeleaf |
| № 3 REST | `dist/03/autoservice.war` | Приложение № 1 с REST API, JSON, XML и XSLT |
| № 4 JMS | `dist/04/autoservice.war` | Приложение № 3 с JMS, журналом и уведомлениями |

Папка `dist` входит в архив готового комплекта на [странице релиза](../../releases/latest). Исходники лежат в модулях `domain`, `jakarta-app` и `spring-app`. H2 хранит данные в файлах. Для Spring и Jakarta EE используются отдельные базы. Все три сборки Jakarta EE работают с одной базой WildFly, поэтому при переходе от работы № 1 к № 3 и № 4 каталог сохраняется.

## Работа № 1 Jakarta EE

В `domain` классы `Car` и `Repair` задают JPA-модель, а `CatalogRepository` выполняет запросы и изменения через `EntityManager`. `CatalogService` — сессионный EJB с управляемыми контейнером транзакциями. `CarServlet` и `RepairServlet` обрабатывают формы и передают данные в JSP. Миграции Flyway `V1__create_catalog.sql` и `V2__seed_catalog.sql` внутри `domain/src/main/resources/db/migration` создают таблицы и наполняют их демонстрационными данными.

Для запуска нужен JDK 25 и WildFly 39.0.1.Final. Распакуйте [WildFly](https://www.wildfly.org/downloads/), укажите его путь в переменной `WILDFLY_HOME` и запустите в PowerShell.

```powershell
& "$env:WILDFLY_HOME/bin/standalone.bat" -c standalone-full.xml
```

В другом PowerShell из корня комплекта установите источник данных и разверните приложение через CLI.

```powershell
$env:NOPAUSE = 'true'
$cli = "$env:WILDFLY_HOME/bin/jboss-cli.bat"
& $cli --connect --file=setup/datasource.cli
$war = (Resolve-Path 'dist/01/autoservice.war').Path
& $cli --connect --command="deployment deploy-file `"$war`" --replace"
```

Откройте [каталог автомобилей](http://localhost:8080/autoservice/cars) и [список заявок](http://localhost:8080/autoservice/repairs). В веб-консоли управления WildFly по адресу `http://localhost:9990/console/` раздел **Deployments** показывает развёртывания, а **Configuration → Subsystems** — источники данных, JMS и почтовые сессии. Для входа в веб-консоль добавьте локального **Management User** через `add-user.bat`. Управление через CLI с той же машины использует локальную аутентификацию. [Руководство администратора WildFly](https://docs.wildfly.org/39/Admin_Guide.html)

## Работа № 2 Spring

Используется та же модель, слой данных и те же SQL-миграции. Приложение запускается на Spring Boot 4.0.6 с Hibernate. Сервисный слой — Spring Bean `CatalogService` с аннотацией `@Transactional`. Контроллеры Spring MVC обрабатывают HTML-формы. Thymeleaf формирует страницы списка и редактирования. База появится в `.runtime/spring-autoservice.mv.db`.

```powershell
java -jar dist/02/autoservice-spring.jar
```

Откройте [Spring MVC](http://localhost:8082/cars). На обеих веб-версиях сценарий одинаковый: добавьте автомобиль, создайте для него заявку, измените её статус, удалите заявку, затем автомобиль. [Документация Spring Boot 4.0](https://docs.spring.io/spring-boot/4.0/tutorial/first-application/index.html)

## Работа № 3 REST

JAX-RS и Spring REST поддерживают маршрутизацию по аннотациям, согласование форматов по HTTP-заголовкам и сериализацию DTO. В JAX-RS маршруты задаются через `@Path`, форматы — через `@Consumes` и `@Produces`, расширения реализуются через провайдеры. Spring REST использует `@RestController`, аннотации `@GetMapping`, `@PostMapping` и преобразователи HTTP-сообщений. Для работы № 3 выбран JAX-RS, поскольку WildFly уже предоставляет реализацию RESTEasy, а ресурсы могут вызвать тот же транзакционный EJB, что и JSP-интерфейс. Провайдер XML-ответов позволяет добавлять инструкцию XSLT единообразно для списков, карточек и ошибок каталога. [Спецификация Jakarta REST](https://jakarta.ee/specifications/restful-ws/3.1/jakarta-restful-ws-spec-3.1)

Разверните `dist/03/autoservice.war` той же командой CLI, заменив путь к файлу. Оставьте имя файла `autoservice.war`, поскольку ссылки в XSLT используют контекст `/autoservice`.

| Метод | Путь относительно `/autoservice/api` | Ответ |
|---|---|---|
| GET | `/cars`, `/repairs` | 200 со списком |
| GET | `/cars/{id}`, `/repairs/{id}` | 200 с карточкой, 404 при отсутствии записи |
| POST | `/cars`, `/repairs` | 201 с карточкой и заголовком Location |
| PUT | `/cars/{id}`, `/repairs/{id}` | 200 с обновлённой карточкой |
| DELETE | `/cars/{id}`, `/repairs/{id}` | 204 после удаления |

Некорректное значение даёт 400, отсутствующая запись — 404, повторный госномер или попытка удалить автомобиль с заявками — 409. JSON-список имеет вид `{"items":[...]}`. В XML используются корни `cars` и `repairs`; элементы списка называются `car` и `repair`. Формат тела запроса выбирается через `Content-Type`, формат ответа — через `Accept`.

```powershell
curl.exe -H "Accept: application/json" http://localhost:8080/autoservice/api/cars
curl.exe -H "Accept: application/xml" http://localhost:8080/autoservice/api/repairs

$body = '{"plate":"TEST630","make":"Lada","model":"Vesta","ownerName":"Demo"}'
Invoke-RestMethod -Uri http://localhost:8080/autoservice/api/cars -Method Post `
  -ContentType 'application/json' -Headers @{Accept='application/xml'} -Body $body
```

Для `POST /repairs` укажите в `carId` идентификатор существующего автомобиля. Пример XML-запроса для автомобиля № 1.

```xml
<repair>
    <carId>1</carId>
    <title>Замена масла</title>
    <description>Заменить масло и фильтр</description>
    <status>NEW</status>
</repair>
```

Сразу после XML-декларации ответ содержит `<?xml-stylesheet type="text/xsl" href="/autoservice/catalog.xsl"?>`. Если браузер запрашивает HTML при открытии [списка заявок REST](http://localhost:8080/autoservice/api/repairs), сервер применяет к XML ту же таблицу стилей и возвращает готовую страницу. Стиль отображает список и карточки, добавляет переходы к обоим спискам, а из карточки заявки — к связанному автомобилю. [О поддержке XSLT в Chrome](https://developer.chrome.com/docs/web-platform/deprecating-xslt)

## Работа № 4 JMS

Миграция `V3__create_change_log.sql` создаёт журнал. Для всех операций создания, изменения и удаления бизнес-слой посылает в JMS `TextMessage` с JSON. Поля сообщения содержат версию схемы, UUID, время UTC, тип операции, тип и ID сущности, а также снимки данных до и после изменения, где они существуют.

Используется топик, потому что одно изменение должны получить два независимых обработчика. Оба MDB подписаны с разными постоянными подписками. Публикация через управляемую фабрику `java:/JmsXA` участвует в транзакции изменения. `AuditListener` проверяет тип сообщения и структуру JSON, затем записывает событие в `change_log`. UUID предотвращает появление повторных строк при повторной доставке. `NotificationListener` проверяет то же сообщение и отправляет письмо, если заявка перешла в `COMPLETED` или была создана сразу в этом статусе. Изменение описания уже завершённой заявки повторно письмо не инициирует. При сбое SMTP контейнер может повторить обработку. SMTP сам по себе допускает дубликат, если сбой произошёл после приёма письма и до подтверждения сообщения JMS.

Настройте ресурсы и перезагрузите сервер.

```powershell
& $cli --connect --file=setup/jms.cli
& $cli --connect --command=reload
```

Запустите SMTP-приёмник Mailpit из корня проекта. WildFly подключается к `127.0.0.1:11025`, а письма доступны в [веб-интерфейсе Mailpit](http://127.0.0.1:8025). Оба порта доступны только с локальной машины.

```powershell
docker compose up -d mailpit
```

Если Docker недоступен, можно запустить [исполняемый файл Mailpit для Windows](https://mailpit.axllent.org/docs/install/) из папки, в которую он распакован.

```powershell
.\mailpit.exe --smtp 127.0.0.1:11025 --listen 127.0.0.1:8025
```

Разверните `dist/04/autoservice.war` через CLI. В [списке заявок](http://localhost:8080/autoservice/repairs) переведите заявку из статуса «В работе» в статус «Завершена». Откройте [журнал](http://localhost:8080/autoservice/audit) и проверьте запись `UPDATE`. Письмо для `dispatcher@example.test` появится в [Mailpit](http://127.0.0.1:8025). Для другого получателя задайте JVM-свойство `autoservice.mail.recipients` при запуске WildFly. Оно принимает список адресов через запятую. Свойство `autoservice.mail.from` меняет отправителя. SMTP-хост и порт задаются в `setup/jms.cli`.

## Сборка из исходников

Команды рассчитаны на Windows PowerShell и JDK 25. Maven Wrapper загрузит Maven 3.9.11 при первом запуске. Сохраняйте нужный WAR до сборки следующего профиля, поскольку итоговый файл имеет одинаковое имя. Используйте `clean` при смене профиля.

```powershell
.\mvnw.cmd -pl jakarta-app -am clean package -Ppractice1
.\mvnw.cmd -pl spring-app -am clean package
.\mvnw.cmd -pl jakarta-app -am clean package -Ppractice3
.\mvnw.cmd -pl jakarta-app -am clean package
```

WAR появляется в `jakarta-app/target/autoservice.war`, загрузочный JAR — в `spring-app/target/autoservice-spring.jar`.

В модуле `domain` Lombok генерирует методы доступа для сущностей и DTO. Maven запускает обработчик аннотаций при компиляции. При сборке через IDE включите обработку аннотаций.

## Проверка

`setup/verify.py` создаёт и удаляет временные записи. Для работ № 1 и № 2 проверяются формы, операции CRUD и ограничение связи. Для № 3 проверяются HTTP-статусы, JSON и XML на входе и выходе, инструкция XSLT и HTML-страницы списков и карточек. Для № 4 дополнительно проверяются журнал и одно SMTP-письмо через API Mailpit при переходе в завершённый статус.

```powershell
python setup/verify.py 1 http://127.0.0.1:8080/autoservice
python setup/verify.py 2 http://127.0.0.1:8082
python setup/verify.py 3 http://127.0.0.1:8080/autoservice
python setup/verify.py 4 http://127.0.0.1:8080/autoservice
```

## Запуск на Linux

Понадобятся JDK 25, распакованный WildFly 39.0.1.Final и Python 3 для автоматических проверок. Для демонстрации JMS нужен Docker с Compose либо отдельный исполняемый файл Mailpit. Распакуйте архив готового комплекта и выполняйте команды из каталога с `compose.yaml`.

### 1 Jakarta EE

В первом терминале укажите путь к распакованному WildFly и запустите сервер.

```bash
export WILDFLY_HOME="$HOME/opt/wildfly-39.0.1.Final"
java -version
bash "$WILDFLY_HOME/bin/standalone.sh" -c standalone-full.xml
```

Во втором терминале из корня комплекта задайте тот же путь, добавьте источник данных и разверните WAR.

```bash
export WILDFLY_HOME="$HOME/opt/wildfly-39.0.1.Final"
cli="$WILDFLY_HOME/bin/jboss-cli.sh"
bash "$cli" --connect --file=setup/datasource.cli
bash "$cli" --connect --command="deployment deploy-file \"$PWD/dist/01/autoservice.war\" --replace"
python3 setup/verify.py 1 http://127.0.0.1:8080/autoservice
```

Веб-интерфейс открывается по адресу `http://127.0.0.1:8080/autoservice/cars`.

### 2 Spring MVC

Запустите приложение в отдельном терминале из корня комплекта.

```bash
java -jar dist/02/autoservice-spring.jar
```

Когда приложение запустится, выполните проверку из другого терминала. Веб-интерфейс доступен по адресу `http://127.0.0.1:8082/cars`.

```bash
python3 setup/verify.py 2 http://127.0.0.1:8082
```

### 3 REST

Во втором терминале, где задана переменная `cli`, замените WAR первой практики сборкой REST. Затем запросите один ресурс в двух форматах и запустите проверку.

```bash
bash "$cli" --connect --command="deployment deploy-file \"$PWD/dist/03/autoservice.war\" --replace"
curl -fsS -H 'Accept: application/json' http://127.0.0.1:8080/autoservice/api/cars
curl -fsS -H 'Accept: application/xml' http://127.0.0.1:8080/autoservice/api/cars
python3 setup/verify.py 3 http://127.0.0.1:8080/autoservice
```

### 4 JMS и Mailpit

Запустите Mailpit и настройте серверные ресурсы.

```bash
docker compose up -d mailpit
bash "$cli" --connect --file=setup/jms.cli
bash "$cli" --connect --command=reload
```

Если используете отдельную сборку Mailpit для Linux, запустите её в другом терминале вместо команды Docker.

```bash
./mailpit --smtp 127.0.0.1:11025 --listen 127.0.0.1:8025
```

После перезапуска WildFly разверните сборку № 4 и пройдите сквозную проверку.

```bash
bash "$cli" --connect --command="deployment deploy-file \"$PWD/dist/04/autoservice.war\" --replace"
python3 setup/verify.py 4 http://127.0.0.1:8080/autoservice
```

Журнал открывается по адресу `http://127.0.0.1:8080/autoservice/audit`, письма — по адресу `http://127.0.0.1:8025`. После демонстрации контейнер можно остановить командой `docker compose stop mailpit`.

### Сборка всех практик на Linux

Если вы клонировали репозиторий, следующая последовательность создаёт те же пути в `dist`, что и в готовом архиве.

```bash
./mvnw -pl jakarta-app -am clean package -Ppractice1 &&
  install -Dm644 jakarta-app/target/autoservice.war dist/01/autoservice.war &&
./mvnw -pl spring-app -am clean package &&
  install -Dm644 spring-app/target/autoservice-spring.jar dist/02/autoservice-spring.jar &&
./mvnw -pl jakarta-app -am clean package -Ppractice3 &&
  install -Dm644 jakarta-app/target/autoservice.war dist/03/autoservice.war &&
./mvnw -pl jakarta-app -am clean package &&
  install -Dm644 jakarta-app/target/autoservice.war dist/04/autoservice.war
```
