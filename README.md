# Book CRUD — управление библиотекой книг

Настольное приложение на JavaFX + PostgreSQL для ведения каталога книг.

## Функции
- CRUD (создание, чтение, обновление, удаление с подтверждением)
- Валидация полей (название 3–100, автор 3–50, описание ≤255, год 0–2100, жанр)
- Защита от дубликатов по паре «название + автор»
- Поиск, фильтрация по жанру, сортировка кликом по заголовку столбца
- Пагинация по 20 записей
- Автоматические `createdAt` / `updatedAt`, UUID в качестве ключа

## Стек
Java 21, JavaFX 21.0.2, PostgreSQL JDBC 42.7.15, Maven, JUnit 5, Mockito, H2 (тесты).

## Структура
`model` → `dao` → `service` → `ui`, плюс `db/Database.java` для подключения и `resources/db/schema.sql`.

## База данных
CREATE DATABASE bookdb;

Параметры подключения — в Database.java (URL jdbc:postgresql://localhost:5432/bookdb, пользователь postgres, пароль 2507). Таблица books создаётся автоматически при старте.

## Запуск 
mvn clean javafx:run

## Сборка JAR
mvn clean package
java -jar target/book-crud-1.0.0.jar

## Тесты
mvn clean test
