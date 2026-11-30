# P0-03. Матрица версий учебного банка

Версии для [задачи #4](https://github.com/bank-learning-project/app/issues/4) выбраны 30 ноября 2026 года. На Mac mini, MacBook и в CI используется один набор версий. Для Java выбрана текущая non-LTS ветка. Maven 4 включён как отдельный эксперимент с release candidate.

## Сборка и приложение

| Компонент | Выбранная версия | Что использовать | Источник |
| --- | --- | --- | --- |
| JDK | Eclipse Temurin `27.0.1.1+4` | Одна сборка JDK для Maven и запуска Jetty. | [Temurin 27](https://github.com/adoptium/temurin27-binaries/releases/tag/jdk-27.0.1.1%2B4) |
| Maven | `4.0.0-rc-7` | Версию дистрибутива задаёт Maven Wrapper. Для первой проверки выбран POM с `modelVersion` `4.0.0`. | [Apache Maven](https://maven.apache.org/docs/4.0.0-rc-7/release-notes.html) |
| Vaadin Platform | `25.3.7` | BOM `com.vaadin:vaadin-bom` выбирает Flow `25.3.9`. | [Состав выпуска](https://github.com/vaadin/platform/releases/tag/25.3.7) |
| Node.js | `24.22.3` LTS | Сборка интерфейса. Vaadin 25.3 поддерживает ветку Node.js 24. | [Node.js](https://nodejs.org/en/blog/release/v24.22.3) · [Требования Vaadin](https://vaadin.com/docs/latest/compatibility) |
| Jetty | `12.1.15` | Внешний контейнер WAR. Окружение Jakarta EE 11 (`ee11-deploy`) предоставляет Servlet 6.1. | [Jetty](https://jetty.org/download.html) · [Jakarta EE 11 в Jetty](https://jetty.org/docs/jetty/12.1/programming-guide/migration/12.0-to-12.1.html) |
| PostgreSQL | `19.0` | Образ `postgres:19.0-trixie` для отдельной учебной базы. | [PostgreSQL](https://www.postgresql.org/support/versioning/) · [Образ PostgreSQL](https://github.com/docker-library/docs/blob/master/postgres/README.md) |
| pgJDBC | `42.7.15` | Драйвер приложения `org.postgresql:postgresql`. | [pgJDBC](https://jdbc.postgresql.org/) |
| Flyway | `13.13.0` | Для `org.flywaydb:flyway-core` и `org.flywaydb:flyway-database-postgresql` выбрана одна версия. В справочнике Redgate старшая проверенная версия PostgreSQL — 18. Сочетание с 19.0 требует запуска. | [Flyway Engine](https://documentation.red-gate.com/flyway/release-notes-and-older-versions/release-notes-for-flyway-engine) · [Модуль PostgreSQL](https://documentation.red-gate.com/flyway/reference/database-driver-reference/postgresql-database) |

## Интеграции

| Компонент | Выбранная версия | Граница проверки | Источник |
| --- | --- | --- | --- |
| Camunda 8 | `8.10.12` | Отдельный движок и клиент `io.camunda:camunda-client-java` той же версии. | [Выпуски Camunda 8.10](https://docs.camunda.io/docs/reference/announcements-release-notes/8100/8100-release-notes/) |
| Apache Artemis | `2.57.0` | Отдельный брокер и клиент `org.apache.artemis:artemis-jakarta-client` той же версии. | [Выпуск Artemis](https://artemis.apache.org/components/artemis/download/) · [Клиент Jakarta](https://central.sonatype.com/artifact/org.apache.artemis/artemis-jakarta-client/2.57.0) |
| Eclipse BIRT | `4.25.0` | Report Engine внутри JVM приложения. | [Дистрибутив BIRT](https://download.eclipse.org/birt/updates/release/4.25.0/) |

## Что предстоит проверить

Все проверки ниже ожидают запуска на выбранных версиях. Уже выполненный запрос через `psql` вернул PostgreSQL 16.15 (Homebrew) на Mac mini. Результат относится к локальной установке.

| Проверка | Как определить успех |
| --- | --- |
| Flyway и PostgreSQL 19 | На пустой базе первая команда `migrate` применяет пробную миграцию, `validate` проходит, повторный `migrate` применяет 0 миграций. Сохранить предупреждения о версии СУБД, если они появятся. |
| WAR, Jetty и JDBC | Maven Wrapper на JDK 27 собирает WAR. После развёртывания в Jetty страница `/versions` показывает версию JVM, версию загруженного JDBC-драйвера и ответ PostgreSQL 19.0 на `SELECT version()`. |
| Camunda | Java-клиент получает ответ на запрос топологии к запущенному движку. |
| Artemis | Клиент отправляет одно тестовое сообщение и получает из очереди сообщение с тем же содержимым. |
| BIRT | Приложение на JDK 27 формирует PDF из минимального шаблона. При открытии PDF виден ожидаемый текст. |

После каждой проверки в задаче или PR указываются команда, фактические версии, результат и существенные предупреждения. По этим результатам обновляется статус матрицы.
