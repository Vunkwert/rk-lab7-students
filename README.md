## Тема работы
Получение JSON в приложениях

## Цель работы
Изучить способы работы с REST API из сторонних приложений и реализовать JavaFX-клиент с отображением данных в `TableView` и выполнением CRUD-операций и фильтрации через HTTP-запросы в формате JSON.
## Архитектура проекта
- **Стек:** Java (17 / OpenJDK), Spring Boot 3 (Spring Web, JDBC), Maven, JavaFX, Jackson (`jackson-databind`), `java.net.http.HttpClient`.
- **СУБД:** PostgreSQL (`rk_lab7_students`, таблицы `departments` и `students`); при необходимости/тестировании может использоваться H2.
- **Основные слои:**
    - **Server — Controller (`@RestController`):** обрабатывает входящие HTTP-запросы по базовому пути `/v1/students` (`GET /v1/students`, `GET /v1/students/{id}`, `POST /v1/students`, `PUT /v1/students/{id}`, `DELETE /v1/students/{id}`, фильтрация по параметру `department`) и возвращает JSON с соответствующими HTTP-статусами (`200`, `201`, `204`, `404`).
    - **Server — Repository / DAO (`JdbcTemplate`, `RowMapper`):** выполняет SQL-запросы к таблицам `students` и `departments` в PostgreSQL, связывая студента с отделением/направлением (`department_id`).
    - **Client — API Client (`StudentApiClient`):** формирует и отправляет `GET`, `POST`, `PUT` и `DELETE` запросы на `http://127.0.0.1:8080/v1/students` и преобразует JSON-ответы/тела запросов через Jackson `ObjectMapper`.
    - **Client — UI / Controller (`MainController`, `HelloApplication`, `Launcher`):** строит интерфейс JavaFX (`TableView`, поля ввода, кнопки CRUD и поиска/фильтрации) и синхронизирует отображаемые данные с сервером.
- **Ключевые аннотации:**
    - На сервере: `@SpringBootApplication`, `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`.
    - В клиенте (Jackson): `@JsonIgnoreProperties(ignoreUnknown = true)`.
- **Описание моделей данных и DTO в Spring:**
    - Модель/сущность студента (`Student`): идентификатор (`id`), имя (`name`), возраст (`age`), учебная группа (`groupName`), связанный объект отделения (`department`).
    - Модель/сущность отделения (`Department`): идентификатор (`id`), наименование (`title`).
    - Отдельные DTO-классы не выделялись (либо сериализация/десериализация выполняется напрямую через модели `Student` и `Department`, принимаемые/возвращаемые контроллером в формате JSON).
- **Описание моделей данных и DTO в JavaFX приложении:**
    - `ru.kafpin.lab7.fx.model.Student` (`id`, `name`, `age`, `groupName`, `department`, вспомогательный метод `getDepartmentTitle()` для отображения в таблице).
    - `ru.kafpin.lab7.fx.model.Department` (`id`, `title`, переопределён `toString()`).
    - Выступают клиентскими моделями/DTO для десериализации JSON-ответов сервера и сериализации запросов на создание и обновление записей.
- **Какие Dao из JavaFX приложения были изменены для работы с внешним сервисом:**
    - Прямой доступ к БД из клиентского приложения не используется: вместо локальных DAO, обращающихся к СУБД, реализован сетевой клиент `StudentApiClient` поверх `java.net.http.HttpClient` и Jackson `ObjectMapper`, который делегирует все операции чтения, создания, обновления, удаления и фильтрации внешнему REST API серверу (`http://127.0.0.1:8080/v1/students`).

## Алгоритм работы
1. Запускается СУБД PostgreSQL с базой `rk_lab7_students` и таблицами `departments` и `students`.
2. Запускается серверное приложение Spring Boot (`StudentsApiApplication`), поднимающее REST API на порту `8080`.
3. Запускается клиентское приложение JavaFX (`Launcher` / `HelloApplication` / `javafx:run`).
4. При открытии окна `MainController` вызывает `StudentApiClient.findAll(null)` (`GET /v1/students`), получает JSON-массив студентов, парсит его через Jackson в список `Student` и заполняет `TableView`.
5. При нажатии **«Получить по ID»** отправляется `GET /v1/students/{id}`; при нажатии **«По группе»** — `GET /v1/students?department=...`; при нажатии **«Все студенты»** загружается полный список.
6. При заполнении формы и нажатии **«Добавить»** клиент сериализует объект `Student` в JSON и отправляет `POST /v1/students`, после чего обновляет таблицу.
7. При выборе строки в таблице и нажатии **«Изменить выбранного»** отправляется `PUT /v1/students/{id}` с изменёнными данными, а при нажатии **«Удалить»** — `DELETE /v1/students/{id}`, после чего список перезагружается с сервера.

## Скриншоты результатов тестирования

### Запуск REST API сервера и проверка ответа
![Запуск REST API сервера и проверка ответа](screenshots/api-get.png)

### Стартовое окно JavaFX-клиента со списком студентов
![Стартовое окно JavaFX-клиента](screenshots/fx-list.png)

### Поиск по ID и фильтрация по группе
![Поиск по ID и фильтрация по группе](screenshots/fx-filter.png)

### Добавление, редактирование и удаление записи (CRUD)
![Добавление, редактирование и удаление записи](screenshots/fx-crud.png)