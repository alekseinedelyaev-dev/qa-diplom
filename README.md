
# Дипломный проект «Тестировщик»

## О проекте

Дипломный проект по профессии «Тестировщик» в Нетологии.

В рамках проекта выполнена автоматизация тестирования веб-сервиса «Путешествие дня», который позволяет приобрести тур «Марракэш» двумя способами:

- оплата банковской картой;
- покупка в кредит.

Автоматизированные проверки охватывают работу пользовательских форм, валидацию полей, обработку ответов банковского эмулятора и сохранение информации об операциях в базе данных.

Тестирование проводится с использованием двух СУБД: MySQL и PostgreSQL.

## Используемые технологии

- Java 17
- Gradle 8.8
- JUnit 5
- Selenide 7.7.3
- Allure
- JDBC
- Docker Compose
- MySQL 8.0
- PostgreSQL 16
- Git и GitHub

## Требования для запуска

На компьютере должны быть установлены:

- Java 17;
- Docker Desktop с запущенным Docker Engine;
- Git;
- Google Chrome для выполнения UI-тестов.

Для работы с проектом можно использовать IntelliJ IDEA.

Отдельно устанавливать Gradle не требуется: в проекте предусмотрен Gradle Wrapper.

Все команды ниже выполняются в PowerShell из корневой папки проекта.

## 1. Запуск Docker-контейнеров

Запустить контейнеры:

```powershell
docker compose up -d
```

Команда запускает MySQL, PostgreSQL и банковский эмулятор.

Проверить состояние контейнеров:

```powershell
docker compose ps
```

Перед запуском приложения необходимо дождаться готовности базы данных и банковского эмулятора.

## 2. Запуск приложения с MySQL

Открыть файл `application.properties` и установить следующие параметры:

```properties
spring.credit-gate.url=http://localhost:9999/credit
spring.payment-gate.url=http://localhost:9999/payment
spring.datasource.url=jdbc:mysql://localhost:3306/app
spring.datasource.username=app
spring.datasource.password=pass
spring.jpa.hibernate.ddl-auto=update
```

В отдельном терминале запустить приложение:

```powershell
java -jar aqa-shop.jar --spring.config.location=file:./application.properties
```

Дождаться сообщения об успешном запуске приложения.

Веб-сервис доступен по адресу:

http://localhost:8080

Банковский эмулятор принимает запросы на порту `9999`.

## 3. Запуск автотестов с MySQL

Не останавливая приложение, открыть ещё один терминал в корневой папке проекта.

Запустить все тесты:

```powershell
.\gradlew.bat test -Ddb=mysql --rerun-tasks
```

Для запуска только теста подключения к базе данных:

```powershell
.\gradlew.bat test --tests "ru.netology.test.DatabaseConnectionTest" -Ddb=mysql --rerun-tasks
```

Для запуска только тестов оплаты банковской картой:

```powershell
.\gradlew.bat test --tests "ru.netology.test.PaymentTest" -Ddb=mysql --rerun-tasks
```

Для запуска только тестов покупки в кредит:

```powershell
.\gradlew.bat test --tests "ru.netology.test.CreditTest" -Ddb=mysql --rerun-tasks
```

HTML-отчёт Gradle формируется по пути:

`build/reports/tests/test/index.html`

Если часть тестов завершится неуспешно, Gradle покажет `BUILD FAILED`.

Это не обязательно означает проблему с настройкой окружения: неуспешные проверки могут быть связаны с обнаруженными дефектами тестируемого приложения.

## 4. Запуск приложения с PostgreSQL

Остановить Java-приложение сочетанием `Ctrl+C` в терминале, где оно запущено.

Изменить параметры подключения в `application.properties`:

```properties
spring.credit-gate.url=http://localhost:9999/credit
spring.payment-gate.url=http://localhost:9999/payment
spring.datasource.url=jdbc:postgresql://localhost:5432/app
spring.datasource.username=app
spring.datasource.password=pass
spring.jpa.hibernate.ddl-auto=update
```

Повторно запустить приложение:

```powershell
java -jar aqa-shop.jar --spring.config.location=file:./application.properties
```

Дождаться завершения запуска.

При первом запуске с PostgreSQL приложение создаёт необходимые таблицы при использовании настройки `spring.jpa.hibernate.ddl-auto=update`.

## 5. Запуск автотестов с PostgreSQL

В отдельном терминале выполнить:

```powershell
.\gradlew.bat test -Ddb=postgres --rerun-tasks
```

Для проверки подключения к PostgreSQL:

```powershell
.\gradlew.bat test --tests "ru.netology.test.DatabaseConnectionTest" -Ddb=postgres --rerun-tasks
```

Для запуска тестов оплаты:

```powershell
.\gradlew.bat test --tests "ru.netology.test.PaymentTest" -Ddb=postgres --rerun-tasks
```

Для запуска тестов покупки в кредит:

```powershell
.\gradlew.bat test --tests "ru.netology.test.CreditTest" -Ddb=postgres --rerun-tasks
```

**Важно:** параметр `-Ddb` определяет базу данных, к которой подключаются автотесты.

Само приложение использует настройки из `application.properties`.

Поэтому перед запуском тестов необходимо убедиться, что приложение подключено к той же СУБД, которую проверяют тесты.

## 6. Реализованные автоматизированные тесты

В проекте разработано 33 автоматизированных теста:

- 16 тестов оплаты банковской картой;
- 16 тестов покупки в кредит;
- 1 тест подключения к базе данных.

Используются следующие классы:

| Класс | Назначение |
|---|---|
| `PaymentTest.java` | Проверка оплаты банковской картой |
| `CreditTest.java` | Проверка покупки в кредит |
| `DatabaseConnectionTest.java` | Проверка подключения к СУБД |
| `PaymentPage.java` | Page Object для взаимодействия с формами |
| `DatabaseHelper.java` | Выполнение SQL-запросов и проверка данных |

## 7. Результаты тестирования

Результаты зафиксированных полных запусков:

| СУБД | Всего тестов | Успешно | Неуспешно |
|---|---:|---:|---:|
| MySQL | 33 | 26 | 7 |
| PostgreSQL | 33 | 26 | 7 |

Доля успешных тестов в каждой конфигурации составляет 78,79%.

Неуспешные проверки дополнительно анализировались вручную.

Выявлены проблемы с обработкой отклонённых банковских операций и проверкой значения месяца `00`.

Также зафиксированы случаи принятия числовых значений в поле «Владелец» и отсутствия связи кредитных заявок с заказами через `credit_id`. Для окончательной классификации этих случаев требуется сверка с требованиями.

Подробные результаты приведены в документации проекта.

## 8. Отчёты Gradle и Allure

### Отчёт Gradle

После выполнения тестов HTML-отчёт доступен по пути:

`build/reports/tests/test/index.html`

Открыть его можно командой:

```powershell
Start-Process ".\build\reports\tests\test\index.html"
```

### Отчёт Allure

Результаты Allure формируются в папке:

`build/allure-results`

Для запуска интерактивного отчёта:

```powershell
.\build\allure\commandline\bin\allure.bat serve .\build\allure-results
```

Для создания HTML-отчёта в папке проекта:

```powershell
.\build\allure\commandline\bin\allure.bat generate .\build\allure-results --clean -o .\build\allure-report --single-file
```

После генерации открыть отчёт:

```powershell
Start-Process ".\build\allure-report\index.html"
```

Команды предполагают, что Allure Commandline уже установлен в указанную папку, как в настроенном окружении проекта.

При повторном запуске тестов результаты и отчёты могут обновляться.

## 9. Остановка приложения и контейнеров

Остановить Java-приложение сочетанием:

`Ctrl+C`

Остановить Docker-контейнеры:

```powershell
docker compose down
```

Команда останавливает и удаляет контейнеры, но не удаляет именованные Docker-тома.

## 10. Структура проекта

```text
qa-diplom/
├── docs/
│   ├── Plan.md
│   ├── Issues.md
│   └── Report.md
├── gate-simulator/
├── pic/
├── src/
│   └── test/
│       └── java/
│           └── ru/
│               └── netology/
│                   ├── data/
│                   │   └── DatabaseHelper.java
│                   ├── page/
│                   │   └── PaymentPage.java
│                   └── test/
│                       ├── PaymentTest.java
│                       ├── CreditTest.java
│                       └── DatabaseConnectionTest.java
├── application.properties
├── aqa-shop.jar
├── build.gradle
├── docker-compose.yml
├── gradlew
├── gradlew.bat
├── settings.gradle
└── README.md
```

## 11. Документация

- [План автоматизации тестирования](docs/Plan.md)
- [Отчёт о найденных дефектах](docs/Issues.md)
- [Отчёт о проведённом тестировании](docs/Report.md)

## 12. Итоги

В ходе дипломного проекта подготовлено окружение для тестирования веб-сервиса с двумя СУБД: MySQL и PostgreSQL.

Реализованы автоматизированные проверки пользовательского интерфейса, обработки банковских операций и сохранения данных.

Выполнены тестовые запуски на обеих СУБД. Результаты сохранены в отчётах Gradle, Allure и документации проекта.

Обнаруженные отклонения описаны в отчёте о дефектах. Исправление ошибок тестируемого приложения не входит в задачи данного дипломного проекта.
