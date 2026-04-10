# 🛰️ Система управления спутниковыми группировками

## Общее описание

Система состоит из двух независимых микросервисов:

1. **Space Operation Center (Server)** — основной сервис управления спутниками
2. **Mission Scheduler (Client)** — сервис-планировщик для автоматического выполнения миссий

---

## 🚀 Запуск системы

### Предварительные требования
- Java 21+
- Gradle (или использовать встроенный wrapper)

### Порядок запуска

```bash
# 1. Запустить основной сервис (порт 8080)
cd Server
./gradlew bootRun

# 2. В другом терминале запустить планировщик (порт 8081)
cd Client
./gradlew bootRun
```

---

# 🖥️ Space Operation Center (Server)

## Общая информация

| Параметр | Значение |
|----------|----------|
| **Порт** | 8080 |
| **Контекст** | `/api` |
| **Основной класс** | `ru.bmstu.Main` |
| **Тип хранилища** | In-memory (HashMap) |

## Возможности сервиса

- ✅ Создание спутниковых группировок
- ✅ Добавление спутников связи и ДЗЗ
- ✅ Выполнение миссий для группировок
- ✅ Получение статуса системы
- ✅ Вывод спутников из эксплуатации
- ✅ AOP логирование времени выполнения методов

## Эндпоинты API

### 1. Управление группировками

#### `POST /api/constellations` — Создание группировки со спутниками

**Тело запроса:**
```json
{
  "constellationName": "Орбита-1",
  "satelliteParams": [
    {
      "type": "COMMUNICATION",
      "name": "Связь-1",
      "batteryLevel": 0.85,
      "bandwidth": 500
    },
    {
      "type": "IMAGING",
      "name": "ДЗЗ-1",
      "batteryLevel": 0.92,
      "resolution": 2.5
    }
  ]
}
```

**Ответ (200 OK):**
```json
{
  "constellationName": "Орбита-1",
  "message": "Группировка успешно создана"
}
```

---

#### `POST /api/constellations/satellites` — Добавление спутника в группировку

**Тело запроса:**
```json
{
  "constellationName": "Орбита-1",
  "satelliteParam": {
    "type": "IMAGING",
    "name": "ДЗЗ-3",
    "batteryLevel": 0.65,
    "resolution": 1.2
  }
}
```

**Ответ (200 OK):**
```json
{
  "message": "Спутник успешно добавлен в группировку Орбита-1"
}
```

---

#### `DELETE /api/constellations/{constellationName}/satellites/{satelliteName}` — Удаление спутника

**Пример:** `DELETE /api/constellations/Орбита-1/satellites/Связь-1`

**Ответ (200 OK):**
```json
{
  "success": true,
  "message": "Спутник Связь-1 успешно удален из группировки Орбита-1"
}
```

**Ответ (404 Not Found):**
```json
{
  "success": false,
  "message": "Спутник Связь-1 не найден в группировке Орбита-1"
}
```

---

### 2. Выполнение миссий

#### `POST /api/missions` — Выполнение миссий для группировок

**Тело запроса:**
```json
{
  "constellationNames": ["Орбита-1", "Орбита-2"],
  "activateBeforeMission": true,
  "showStatusAfterMission": true
}
```

**Ответ:** `200 OK` (без тела)

---

#### `POST /api/missions/full-cycle` — Полный цикл миссии

Создаёт группировку → активирует спутники → выполняет миссии → возвращает статус

**Тело запроса:** (как при создании группировки)

**Ответ (200 OK):**
```json
{
  "constellationName": "Орбита-2",
  "satelliteCount": 3,
  "satelliteStatuses": {
    "Связь-3": "Активен",
    "ДЗЗ-4": "Активен"
  },
  "batteryLevels": {
    "Связь-3": 0.9,
    "ДЗЗ-4": 0.8
  }
}
```

---

### 3. Получение информации

#### `GET /api/constellations/status` — Статус всех группировок

**Ответ (200 OK):**
```json
{
  "Орбита-1": {
    "constellationName": "Орбита-1",
    "satelliteCount": 4,
    "satelliteStatuses": {
      "Связь-1": "Активен",
      "ДЗЗ-1": "Не активен"
    },
    "batteryLevels": {
      "Связь-1": 0.75,
      "ДЗЗ-1": 0.3
    }
  }
}
```

---

#### `GET /api/constellations/{name}/status` — Статус конкретной группировки

**Пример:** `GET /api/constellations/Орбита-1/status`

**Ответ:** (как выше, но для одной группировки)

---

#### `GET /api/overview` — Сводка по системе

**Ответ (200 OK):**
```json
{
  "totalConstellations": 2,
  "totalSatellites": 7,
  "activeSatellites": 4,
  "inactiveSatellites": 3,
  "criticalBatterySatellites": 1,
  "constellations": ["Орбита-1", "Орбита-2"]
}
```

---

### 4. Health Check

#### `GET /actuator/health` — Проверка доступности

**Ответ (200 OK):**
```json
{
  "status": "UP"
}
```

---

## Модели данных (Server)

### Типы спутников

| Тип | Параметры | Особенности |
|-----|-----------|-------------|
| `COMMUNICATION` | `bandwidth` (Мбит/с) | Передача данных, потребление 5% энергии |
| `IMAGING` | `resolution` (м/пиксель) | Съёмка территории, потребление 8% энергии |

### Структуры DTO

```java
// Запрос на создание группировки
CreateConstellationRequest {
    String constellationName;
    List<SatelliteParam> satelliteParams;
}

// Базовый класс параметров спутника (полиморфный)
SatelliteParam {
    SatelliteType type;  // COMMUNICATION или IMAGING
    String name;
    double batteryLevel;
}

// Запрос на выполнение миссии
MissionRequest {
    List<String> constellationNames;
    boolean activateBeforeMission;
    boolean showStatusAfterMission;
}

// Ответ со статусом группировки
ConstellationStatusResponse {
    String constellationName;
    int satelliteCount;
    Map<String, String> satelliteStatuses;  // имя → статус
    Map<String, Double> batteryLevels;      // имя → уровень заряда
}
```

---

# ⏰ Mission Scheduler (Client)

## Общая информация

| Параметр | Значение |
|----------|----------|
| **Порт** | 8081 |
| **Контекст** | `/api/scheduler` |
| **Основной класс** | `ru.bmstu.scheduler.MissionSchedulerApplication` |
| **Пул потоков** | 5 |
| **Тип планирования** | Cron (6 полей, включая секунды) |

## Возможности сервиса

- ✅ Чтение миссий из `application.yaml`
- ✅ Автоматический запуск по cron-расписанию
- ✅ Ручной запуск миссий через REST API
- ✅ Просмотр списка миссий
- ✅ Статистика выполнения
- ✅ Health check (проверка доступности основного сервиса)
- ✅ Graceful shutdown (завершение запущенных задач)

## Конфигурация миссий (`application.yaml`)

```yaml
server:
  port: 8081

app:
  space-center-service:
    url: "http://localhost:8080/api"
    missions:
      - targetType: CONSTELLATION
        constellationName: "Орбита-1"
        cron: "0 */1 * * * *"           # каждую минуту

      - targetType: CONSTELLATION
        constellationName: "Орбита-2"
        cron: "0 */2 * * * *"           # каждые 2 минуты

      - targetType: SINGLE_SATELLITE
        constellationName: "Орбита-1"
        satelliteName: "Связь-1"
        cron: "0 */3 * * * *"           # каждые 3 минуты

logging:
  level:
    ru.bmstu.scheduler: INFO
```

## Эндпоинты API (Scheduler)

### 1. Просмотр миссий

#### `GET /api/scheduler/missions` — Список всех миссий

**Ответ (200 OK):**
```json
[
  {
    "targetType": "CONSTELLATION",
    "constellationName": "Орбита-1",
    "satelliteName": null,
    "cron": "0 */1 * * * *"
  },
  {
    "targetType": "SINGLE_SATELLITE",
    "constellationName": "Орбита-1",
    "satelliteName": "Связь-1",
    "cron": "0 */3 * * * *"
  }
]
```

---

#### `GET /api/scheduler/missions/{index}` — Миссия по индексу

**Пример:** `GET /api/scheduler/missions/0`

**Ответ (200 OK):** (как элемент массива выше)

**Ответ (404 Not Found):** при неверном индексе

---

### 2. Ручной запуск миссий

#### `POST /api/scheduler/missions/constellation/{constellationName}/run` — Запуск для группировки

**Параметры:**
- `activateBeforeMission` (query, default: `true`) — активировать ли спутники

**Пример:** `POST /api/scheduler/missions/constellation/Орбита-1/run?activateBeforeMission=true`

**Ответ (200 OK):**
```json
{
  "status": "success",
  "message": "Миссия для группировки Орбита-1 успешно выполнена"
}
```

**Ответ (500 Internal Server Error):**
```json
{
  "status": "error",
  "message": "Ошибка при выполнении миссии для группировки Орбита-1"
}
```

---

#### `POST /api/scheduler/missions/satellite/{constellationName}/{satelliteName}/run` — Запуск для спутника

**Параметры:**
- `activateBeforeMission` (query, default: `true`)

**Пример:** `POST /api/scheduler/missions/satellite/Орбита-1/Связь-1/run`

**Ответ:** (аналогично запуску для группировки)

---

### 3. Статистика и мониторинг

#### `GET /api/scheduler/stats` — Статистика планировщика

**Ответ (200 OK):**
```json
{
  "totalMissionsConfigured": 3,
  "schedulerRunning": true,
  "missionsByType": {
    "CONSTELLATION": 2,
    "SINGLE_SATELLITE": 1
  }
}
```

---

#### `GET /api/scheduler/health` — Health check (доступность основного сервиса)

**Ответ (200 OK) — сервис доступен:**
```json
{
  "status": "UP",
  "service": "mission-scheduler",
  "mainServiceUrl": "http://localhost:8080/api"
}
```

**Ответ (503 Service Unavailable) — сервис недоступен:**
```json
{
  "status": "DOWN",
  "service": "mission-scheduler",
  "mainServiceUrl": "http://localhost:8080/api"
}
```

---

## Логирование (Client)

При успешном запуске миссии:
```
🕐 [14:30:00] Запуск запланированной миссии для группировки: Орбита-1
📡 Отправка запроса на выполнение миссии для группировки: Орбита-1
✅ Миссия для группировки Орбита-1 успешно выполнена
```

При ошибке:
```
❌ Ошибка при выполнении миссии для группировки Орбита-1: Connection refused
```

---

## Модели данных (Client)

```java
// Конфигурация миссии из YAML
MissionConfig {
    String targetType;           // CONSTELLATION или SINGLE_SATELLITE
    String constellationName;
    String satelliteName;        // только для SINGLE_SATELLITE
    String cron;                 // cron-выражение
}

// Запрос к основному сервису (для группировки)
MissionRequest {
    List<String> constellationNames;
    boolean activateBeforeMission;
    boolean showStatusAfterMission;
}

// Запрос к основному сервису (для спутника)
SingleSatelliteMissionRequest {
    String constellationName;
    String satelliteName;
    boolean activateBeforeMission;
}
```

---

## 🔄 Сценарии работы

### Сценарий 1: Автоматическое выполнение миссий

1. Планировщик стартует, читает `application.yaml`
2. Регистрирует 3 задачи в `TaskScheduler`
3. **Через 1 минуту** → выполняется миссия для группировки "Орбита-1"
4. **Через 2 минуты** → миссия для "Орбита-2"
5. **Через 3 минуты** → миссия для спутника "Связь-1"

### Сценарий 2: Ручной запуск через API

```bash
# Ручной запуск миссии для группировки
curl -X POST "http://localhost:8081/api/scheduler/missions/constellation/Орбита-1/run"

# Просмотр статистики
curl http://localhost:8081/api/scheduler/stats

# Проверка доступности основного сервиса
curl http://localhost:8081/api/scheduler/health
```

### Сценарий 3: Обработка ошибок

Если основной сервис (порт 8080) недоступен:
- Планировщик логирует ошибку
- Миссия считается проваленной
- Следующие запуски по расписанию продолжаются (планировщик не останавливается)

---

## 🛠️ Технический стек

| Компонент | Server | Client |
|-----------|--------|--------|
| **Java** | 21 | 21 |
| **Spring Boot** | 3.4.2 | 3.4.2 |
| **HTTP клиент** | — | RestClient |
| **Планировщик** | — | TaskScheduler + CronTrigger |
| **Документация API** | Swagger/OpenAPI (springdoc) | Swagger/OpenAPI |
| **Логирование** | System.out () + AOP | SLF4J |
| **Сборка** | Gradle (Kotlin DSL) | Gradle (Kotlin DSL) |
| **Библиотеки** | Lombok | Lombok |

---

## Тестовые запросы (curl)

### Server (порт 8080)

```bash
# 1. Создать группировку
curl -X POST http://localhost:8080/api/constellations \
  -H "Content-Type: application/json" \
  -d '{
    "constellationName": "Тест-Группа",
    "satelliteParams": [
      {"type": "COMMUNICATION", "name": "Тест-Связь", "batteryLevel": 0.9, "bandwidth": 100},
      {"type": "IMAGING", "name": "Тест-ДЗЗ", "batteryLevel": 0.8, "resolution": 1.5}
    ]
  }'

# 2. Получить статус всех группировок
curl http://localhost:8080/api/constellations/status

# 3. Выполнить миссию
curl -X POST http://localhost:8080/api/missions \
  -H "Content-Type: application/json" \
  -d '{"constellationNames": ["Тест-Группа"], "activateBeforeMission": true, "showStatusAfterMission": true}'

# 4. Удалить спутник
curl -X DELETE http://localhost:8080/api/constellations/Тест-Группа/satellites/Тест-Связь

# 5. Получить сводку
curl http://localhost:8080/api/overview
```

### Client (порт 8081)

```bash
# 1. Просмотреть все миссии
curl http://localhost:8081/api/scheduler/missions

# 2. Ручной запуск миссии для группировки
curl -X POST "http://localhost:8081/api/scheduler/missions/constellation/Орбита-1/run"

# 3. Ручной запуск для спутника
curl -X POST "http://localhost:8081/api/scheduler/missions/satellite/Орбита-1/Связь-1/run"

# 4. Статистика
curl http://localhost:8081/api/scheduler/stats

# 5. Health check (проверка доступности основного сервиса)
curl http://localhost:8081/api/scheduler/health
```

---

## Примечания

1. **Cron-выражения** в планировщике используют 6 полей (включая секунды)
2. При запуске планировщика **обязательно должен быть запущен** основной сервис (порт 8080)
3. Все миссии планируются при старте и **не сохраняются** между перезапусками
4. Для просмотра документации API после установки зависимостей:
   - Server: `http://localhost:8080/swagger-ui.html`
   - Client: `http://localhost:8081/swagger-ui.html`
5. Основной сервис использует **in-memory** хранилище — данные теряются при перезапуске
