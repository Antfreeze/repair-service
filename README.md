# Сервис приёма устройств в ремонт

Spring Boot 4.2.0, JDK 25, Maven, JUnit Jupiter.

Приложение ведёт заявки на ремонт устройств: принимает заявку, назначает мастера, меняет
статусы, считает срок ремонта по SLA, строит отчёт по загрузке и получает сводку по заявке
из двух внешних HTTP-заглушек.

## Требования

- JDK 25
- Maven 3.9+
- Spring Boot 4.2.0 (версия зафиксирована в `pom.xml`)

## Сборка и запуск

```bash
mvn clean package
java -jar target/repair-service-1.0.0.jar
```

После запуска приложение доступно на `http://localhost:8080`.

Запуск тестов, включая интеграционные и конкурентный тест:

```bash
mvn verify
```

Если Maven запускается не на JDK 25, укажите JDK явно:

```bash
JAVA_HOME=/path/to/jdk-25 mvn clean verify
```

## Зависимости

- `spring-boot-starter-web` — REST-контроллеры, встроенный Tomcat, Jackson для JSON.
- `spring-boot-starter-validation` — Jakarta Bean Validation, в частности `@NotBlank` для
  обязательных полей запроса.
- `spring-boot-starter-test` — JUnit Jupiter, AssertJ, Hamcrest, Spring Test и MockMvc.
- `spring-boot-configuration-processor` — необязательная зависимость: генерирует метаданные
  конфигурационных свойств для подсказок в IDE и не влияет на работу приложения.

## Архитектура

- `domain` — модель `RepairTicket`, перечисления `TicketStatus` и `TicketPriority`, `Technician`,
  правила переходов и расчёта срока в `TicketRules`.
- `application` — интерфейсы `TicketRepository` и `TechnicianRepository`, сервисы
  `TicketService` и `ReportService`, прикладные исключения.
- `infrastructure` — потокобезопасные реализации репозиториев в памяти.
- `web` — REST-контроллеры, DTO, маппер и обработчик ошибок в формате Problem Details.
- `config` — `Clock`, прикладные сервисы, свойства SLA и загрузчик демо-данных.
- `summary` — модуль HTTP/асинхронности: контроллер сводки, клиент заглушек, две заглушки
  для профиля `demo`.

Spring-аннотации находятся только во внешних слоях (`web`, `infrastructure`, `config`,
`summary`). Пакеты `domain` и `application` не зависят от Spring.

## Демо-данные

При старте `DemoDataLoader` создаёт:

- мастера `Ivan Petrov` (id 1) и `Anna Smirnova` (id 2);
- заявку 1: `Lenovo ThinkPad`, приоритет `NORMAL`, статус `RECEIVED`;
- заявку 2: `Samsung Galaxy`, приоритет `URGENT`, статус `IN_PROGRESS`, мастер 1;
- заявку 3: `Huawei MatePad`, приоритет `NORMAL`, статус `READY`, мастер 2;
- заявку 4: `Apple iPhone`, приоритет `URGENT`, статус `ISSUED`, мастер 1.

Заявка 1 доступна для назначения мастера.

## Цепочка HTTP-запросов

Приём заявки:

```bash
curl -i -X POST http://localhost:8080/tickets \
  -H 'Content-Type: application/json' \
  -d '{"deviceName":"Google Pixel","issueDescription":"Не заряжается","priority":"URGENT"}'
```

Ответ `201 Created` содержит заголовок `Location: http://localhost:8080/tickets/5` и DTO заявки.
Далее в примерах используется id 5.

Получение заявки:

```bash
curl -i http://localhost:8080/tickets/5
```

Назначение мастера и перевод в работу:

```bash
curl -i -X PATCH http://localhost:8080/tickets/5/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"IN_PROGRESS","technicianId":1}'
```

Завершение ремонта:

```bash
curl -i -X PATCH http://localhost:8080/tickets/5/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"READY","resolution":"Заменён разъём питания"}'
```

Выдача устройства:

```bash
curl -i -X PATCH http://localhost:8080/tickets/5/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"ISSUED"}'
```

Фильтрация и отчёт:

```bash
curl -i 'http://localhost:8080/tickets?status=RECEIVED&priority=NORMAL'
curl -i http://localhost:8080/reports/workload
```

Пример ответа отчёта:

```json
{
  "byStatus": {
    "RECEIVED": 1,
    "IN_PROGRESS": 1,
    "READY": 1,
    "ISSUED": 1
  },
  "overdueCount": 0
}
```

## Ошибки

Ошибки возвращаются в формате Problem Details с полем `code`.

Пример недопустимого перехода: новая заявка сразу переводится в `READY`.

```bash
curl -i -X POST http://localhost:8080/tickets \
  -H 'Content-Type: application/json' \
  -d '{"deviceName":"Test phone","issueDescription":"Проблема"}'

curl -i -X PATCH http://localhost:8080/tickets/6/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"READY","resolution":"Готово"}'
```

Ответ:

```json
{
  "detail": "Transition from RECEIVED to READY is not allowed",
  "status": 409,
  "title": "Conflict",
  "code": "INVALID_TRANSITION"
}
```

Коды ошибок:

- `400 INVALID_REQUEST` — некорректный JSON, неизвестный статус или приоритет,
  отсутствующее или пробельное обязательное поле;
- `404 TICKET_NOT_FOUND` — заявка не найдена;
- `404 TECHNICIAN_NOT_FOUND` — мастер не найден;
- `409 INVALID_TRANSITION` — недопустимый переход или проигранное параллельное назначение.

## Настройка SLA

В `src/main/resources/application.yml` заданы значения:

```yaml
repair:
  sla:
    normal: 48h
    urgent: 8h
```

`urgent` должен быть положительным и строго меньше `normal`. Иначе приложение не стартует.

Переопределение без пересборки через аргумент командной строки:

```bash
java -jar target/repair-service-1.0.0.jar --repair.sla.urgent=4h
```

То же самое можно сделать в `application.yml` или через переменную окружения:

```bash
REPAIR_SLA_URGENT=4h java -jar target/repair-service-1.0.0.jar
```

## Модуль HTTP и асинхронности

Сводка по заявке:

```bash
curl -i http://localhost:8080/tickets/1/summary
```

Сводка содержит статус заявки, оценку наличия запчастей (`parts`), оценку срока поставки
(`delivery`) и отдельные поля ошибок `partsError` и `deliveryError`.

Запросы к двум заглушкам выполняются параллельно через `CompletableFuture` с общего
`ExecutorService`. Общий лимит ожидания задаётся в YAML:

```yaml
summary:
  timeout: 2s
  parts-url: http://localhost:8080/stubs/parts
  delivery-url: http://localhost:8080/stubs/delivery
```

Заглушки включаются профилем `demo`:

```bash
java -jar target/repair-service-1.0.0.jar --spring.profiles.active=demo
```

Доступные заглушки:

- `GET /stubs/parts?deviceName=...` — наличие запчастей;
- `GET /stubs/delivery?deviceName=...&delayMs=...` — срок поставки, параметр `delayMs`
  позволяет имитировать задержку.

Если одна заглушка не успела ответить до общего дедлайна, успешная часть сохраняется,
а для второй части заполняется поле ошибки. Пример с искусственной задержкой:

```bash
java -jar target/repair-service-1.0.0.jar \
  --spring.profiles.active=demo \
  --summary.timeout=1s \
  --summary.delivery-url='http://localhost:8080/stubs/delivery?delayMs=5000'

curl -i http://localhost:8080/tickets/1/summary
```

В ответе будет заполнен `parts`, а в `deliveryError` — сообщение о превышении времени ожидания.

При запуске на другом порту адреса заглушек нужно переопределить:

```bash
java -jar target/repair-service-1.0.0.jar \
  --spring.profiles.active=demo \
  --server.port=8081 \
  --summary.parts-url=http://localhost:8081/stubs/parts \
  --summary.delivery-url=http://localhost:8081/stubs/delivery
```

## Тесты

`mvn verify` запускает:

- unit-тесты домена и прикладных сервисов с фиксированным `Clock` и фейковыми
  репозиториями;
- web-тесты через MockMvc: `201` и `Location`, успешная смена статуса, ошибки `400`, `404`,
  `409` с проверкой поля `code`, отчёт по загрузке;
- интеграционные тесты полного контекста: HTTP-цепочка от приёма до выдачи, переопределение
  `repair.sla.urgent=4h`, отказ запуска при некорректной длительности SLA;
- конкурентный тест: два потока одновременно назначают разных мастеров, ровно один запрос
  успешен, второй получает `409`, в заявке сохраняется мастер успешного запроса;
- тест модуля сводки: одна заглушка отвечает, вторая превышает общий таймаут, в ответе есть
  успешные данные и явная ошибка второй части.
