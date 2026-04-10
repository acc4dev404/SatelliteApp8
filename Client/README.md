# Рефакторинг с использованием структурных паттернов Facade и Decorator

## Обзор проекта

В данной версии проекта проведен рефакторинг с использованием структурных паттернов GoF (Facade и Decorator) для оптимизации сервисного слоя и добавления сквозной функциональности через AOP.

### Цель рефакторинга

- **Facade** - создание единого унифицированного интерфейса для сложной подсистемы
- **Decorator** - добавление функциональности логирования времени выполнения методов без изменения их кода
- **DTO (Data Transfer Objects)** - инкапсуляция параметров запросов для упрощения API

---

## Ключевые изменения

### 1. **Переименование сервиса и создание фасада**

#### 📄 `ConstellationService.java` (бывший `SpaceOperationCenterService`)

```java
@Service
public class ConstellationService {
    
    private final ConstellationRepository repository;
    
    public ConstellationService(ConstellationRepository repository) {
        this.repository = repository;
    }
    
    @LogExecutionTime(threshold = 50)
    public void createAndSaveConstellation(String name) {
        SatelliteConstellation constellation = new SatelliteConstellation(name);
        repository.addConstellation(constellation);
    }
    
    @LogExecutionTime
    public void addSatelliteToConstellation(String constellationName, Satellite satellite) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        if (satellite == null) {
            throw new SpaceOperationException("Спутник не может быть null");
        }
        constellation.addSatellite(satellite);
    }
    
    // ... остальные методы (executeMission, activateAllSatellites, showStatus)
}
```

### 2. **Паттерн Facade - единая точка входа**

#### 📄 `SpaceOperationCenterFacade.java`

```java
@Service
public class SpaceOperationCenterFacade {

    private final ConstellationService constellationService;
    private final ISatelliteService satelliteService;

    public SpaceOperationCenterFacade(ConstellationService constellationService,
                                      ISatelliteService satelliteService) {
        this.constellationService = constellationService;
        this.satelliteService = satelliteService;
    }

    @LogExecutionTime(threshold = 200)
    public String createConstellationWithSatellites(CreateConstellationRequest request) {
        String constellationName = request.getConstellationName();

        // Создаем группировку
        constellationService.createAndSaveConstellation(constellationName);

        // Создаем и добавляем спутники
        List<SatelliteParam> satelliteParams = request.getSatelliteParams();
        for (SatelliteParam param : satelliteParams) {
            Satellite satellite = satelliteService.createSatellite(param);
            constellationService.addSatelliteToConstellation(constellationName, satellite);
        }

        return constellationName;
    }

    @LogExecutionTime
    public Satellite addSatelliteToConstellation(AddSatelliteRequest request) {
        Satellite satellite = satelliteService.createSatellite(request.getSatelliteParam());
        constellationService.addSatelliteToConstellation(
                request.getConstellationName(), satellite
        );
        return satellite;
    }

    @LogExecutionTime(threshold = 500)
    public void executeMissions(MissionRequest request) {
        for (String constellationName : request.getConstellationNames()) {
            if (request.isActivateBeforeMission()) {
                constellationService.activateAllSatellites(constellationName);
            }
            constellationService.executeConstellationMission(constellationName);
            if (request.isShowStatusAfterMission()) {
                constellationService.showConstellationStatus(constellationName);
            }
        }
    }

    @LogExecutionTime
    public ConstellationStatusResponse getConstellationStatus(String constellationName) {
        return constellationService.getConstellationStatus(constellationName);
    }
}
```

### 3. **Паттерн Command - DTO для запросов**

#### 📄 `CreateConstellationRequest.java`

```java
@Getter
@ToString
@AllArgsConstructor
public class CreateConstellationRequest {
    private final String constellationName;
    private final List<SatelliteParam> satelliteParams;
}
```

#### 📄 `AddSatelliteRequest.java`

```java
@Getter
@ToString
@AllArgsConstructor
public class AddSatelliteRequest {
    private final String constellationName;
    private final SatelliteParam satelliteParam;
}
```

#### 📄 `MissionRequest.java`

```java
@Getter
@ToString
@AllArgsConstructor
public class MissionRequest {
    private final List<String> constellationNames;
    private final boolean activateBeforeMission;
    private final boolean showStatusAfterMission;
}
```

#### 📄 `ConstellationStatusResponse.java`

```java
@Getter
@ToString
@AllArgsConstructor
public class ConstellationStatusResponse {
    private final String constellationName;
    private final int satelliteCount;
    private final Map<String, String> satelliteStatuses;
    private final Map<String, Double> batteryLevels;
}
```

### 4. **Паттерн Decorator - аннотация и аспект**

#### 📄 `LogExecutionTime.java` (аннотация)

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogExecutionTime {
    String unit() default "ms";
    long threshold() default -1;
}
```

#### 📄 `LoggingAspect.java` (аспект)

```java
@Aspect
@Component
public class LoggingAspect {

    @Around("@annotation(ru.bmstu.annotation.LogExecutionTime)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        LogExecutionTime annotation = method.getAnnotation(LogExecutionTime.class);

        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = signature.getName();

        try {
            return joinPoint.proceed();
        } finally {
            long endTime = System.nanoTime();
            long duration = endTime - startTime;

            String unit = annotation.unit();
            double converted = "ns".equals(unit) ? duration : duration / 1_000_000.0;
            String unitDisplay = "ns".equals(unit) ? "нс" : "мс";

            long threshold = annotation.threshold();
            String level = (threshold > 0 && converted > threshold) ? "WARNING" : "INFO";

            System.out.printf("[%s] %s.%s() выполнен за %.2f %s%n",
                    level, className, methodName, converted, unitDisplay);
        }
    }
}
```

### 5. **Обновленная демонстрация**

#### 📄 `SatelliteSystemDemo.java`

```java
@Component
@Profile("!test")
public class SatelliteSystemDemo implements CommandLineRunner {

    private final SpaceOperationCenterFacade facade;

    public SatelliteSystemDemo(SpaceOperationCenterFacade facade) {
        this.facade = facade;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🚀 ЗАПУСК СИСТЕМЫ УПРАВЛЕНИЯ (FACADE + DECORATOR)");
        System.out.println("=".repeat(80));

        // Демонстрация 1: Создание группировки через фасад
        System.out.println("\n📡 ДЕМО 1: Создание группировки через фасад");
        
        List<SatelliteParam> orbit1Params = Arrays.asList(
                new CommunicationSatelliteParam("Связь-1", 0.85, 500),
                new CommunicationSatelliteParam("Связь-2", 0.75, 1000),
                new ImagingSatelliteParam("ДЗЗ-1", 0.92, 2.5)
        );

        CreateConstellationRequest createRequest = new CreateConstellationRequest(
                "Орбита-1", orbit1Params
        );

        String constellationName = facade.createConstellationWithSatellites(createRequest);
        
        // Демонстрация 2: Выполнение миссий
        System.out.println("\n🎯 ДЕМО 2: Выполнение миссий");
        
        MissionRequest missionRequest = new MissionRequest(
                Arrays.asList("Орбита-1"),
                true,   // активировать перед миссией
                true    // показать статус после миссии
        );

        facade.executeMissions(missionRequest);
        
        // Демонстрация 3: Получение статуса
        System.out.println("\n📊 ДЕМО 3: Получение статуса");
        System.out.println(facade.getConstellationStatus("Орбита-1"));
    }
}
```

---

## Результаты выполнения задания

### Выполненные требования

| Задача                                                               | Реализация |
|----------------------------------------------------------------------|------------|
| Переименовать `SpaceOperationCenterService` в `ConstellationService` | `ConstellationService.java` |
| Создать новый `SpaceOperationCenterFacade` как фасад                 | `SpaceOperationCenterFacade.java` |
| Создать класс `AddSatelliteRequest`                                  | `AddSatelliteRequest.java` |
| Создать класс `MissionRequest`                                       | `MissionRequest.java` |
| Создать дополнительные полезные методы                               | `createConstellationWithSatellites`, `getConstellationStatus` |
| Создать дополнительные DTO                                           | `CreateConstellationRequest`, `ConstellationStatusResponse` |
| Создать аннотацию `@LogExecutionTime`                                | `LogExecutionTime.java` |
| Создать аспект для логирования времени                               | `LoggingAspect.java` |

### Примеры вывода в консоль

```
[INFO] ConstellationService.createAndSaveConstellation() выполнен за 15.23 мс
[INFO] SatelliteService.createSatellite() выполнен за 8.45 мс
[INFO] ConstellationService.addSatelliteToConstellation() выполнен за 5.12 мс
[WARNING] SpaceOperationCenterFacade.createConstellationWithSatellites() выполнен за 234.56 мс
[INFO] SpaceOperationCenterFacade.executeMissions() выполнен за 567.89 мс
```

---

## Реализованные паттерны GoF (полный список)

| Паттерн | Класс/Интерфейс | Назначение |
|---------|-----------------|------------|
| **Facade** | `SpaceOperationCenterFacade` | Унифицированный интерфейс для сложной подсистемы |
| **Decorator** | `LoggingAspect` + `@LogExecutionTime` | Добавление логирования через AOP |
| **Command** | DTO классы (`*Request`) | Инкапсуляция параметров запросов |
| **Builder** | `EnergySystem` (Lombok @Builder) | Пошаговое создание с валидацией |
| **Factory Method** | `ISatelliteFactory` и реализации | Создание спутников по типу |
| **Strategy** | `SatelliteService` | Выбор фабрики по типу параметра |
| **Repository** | `ConstellationRepository` | Хранение и доступ к данным |

---

## Запуск и проверка

```bash
# Сборка проекта
./gradlew clean build

# Запуск приложения (с демонстрацией)
./gradlew bootRun

# Запуск тестов
./gradlew test

# Запуск тестов с подробным выводом
./gradlew test --info

# Запуск с отчетом о покрытии
./gradlew test jacocoTestReport
```

---

## Заключение

В результате рефакторинга были достигнуты следующие улучшения:

1. **Упрощение использования** - фасад скрывает сложность взаимодействия между сервисами
2. **Улучшение читаемости** - DTO четко определяют формат запросов и ответов
3. **Добавление сквозной функциональности** - аспект логирования работает без изменения бизнес-логики
4. **Повышение тестируемости** - новые компоненты покрыты тестами
5. **Следование принципам SOLID** - каждый класс имеет четкую ответственность