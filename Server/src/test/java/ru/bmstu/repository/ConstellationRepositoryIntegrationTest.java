package ru.bmstu.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.bmstu.model.constellation.SatelliteConstellation;
import ru.bmstu.model.satellite.CommunicationSatellite;
import ru.bmstu.model.satellite.ImagingSatellite;
import ru.bmstu.model.satellite.Satellite;
import ru.bmstu.service.ConstellationService;

import static org.junit.jupiter.api.Assertions.*;

/**
 * <p> Интеграционные тесты для ConstellationRepository. </p>
 * <p> Проверяет взаимодействие репозитория с сервисами в контексте Spring Boot.
 * Тестирует полный жизненный цикл группировок и спутников. </p>
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Интеграционные тесты ConstellationRepository")
class ConstellationRepositoryIntegrationTest {

    private static final String CONSTELLATION_NAME = "Тестовая-группировка";
    private static final String COMM_SAT_NAME = "Тест-Связь";
    private static final String IMG_SAT_NAME = "Тест-ДЗЗ";
    private static final double COMM_BANDWIDTH = 500.0;
    private static final double IMG_RESOLUTION = 2.5;
    private static final double COMM_BATTERY = 0.9;
    private static final double IMG_BATTERY = 0.8;

    private static final String CONSTELLATION_A = "Группировка-A";
    private static final String CONSTELLATION_B = "Группировка-B";
    private static final String CONSTELLATION_C = "Группировка-C";

    @Autowired
    private ConstellationRepository repository;

    @Autowired
    private ConstellationService operationCenter;

    private SatelliteConstellation constellation;
    private CommunicationSatellite commSat;
    private ImagingSatellite imgSat;

    @BeforeEach
    void setUp() {
        // Очищаем репозиторий перед каждым тестом
        if (repository.containsConstellation(CONSTELLATION_NAME)) {
            repository.removeConstellation(CONSTELLATION_NAME);
        }

        // Создаем тестовые объекты
        constellation = new SatelliteConstellation(CONSTELLATION_NAME);
        commSat = new CommunicationSatellite(COMM_SAT_NAME, COMM_BATTERY, COMM_BANDWIDTH);
        imgSat = new ImagingSatellite(IMG_SAT_NAME, IMG_BATTERY, IMG_RESOLUTION);
    }

    @Test
    @DisplayName("Полный жизненный цикл: создание группировки -> добавление спутников -> проверка")
    void fullLifecycle_ShouldWorkCorrectly() {
        // 1. Сохраняем группировку в репозиторий
        repository.addConstellation(constellation);

        // Проверка: группировка должна быть в репозитории
        assertTrue(repository.containsConstellation(CONSTELLATION_NAME));
        assertEquals(0, repository.getConstellation(CONSTELLATION_NAME).getSatellites().size());

        // 2. Добавляем спутники в группировку
        SatelliteConstellation retrievedConstellation = repository.getConstellation(CONSTELLATION_NAME);
        retrievedConstellation.addSatellite(commSat);
        retrievedConstellation.addSatellite(imgSat);

        // Проверка: спутники должны быть добавлены
        assertEquals(2, retrievedConstellation.getSatellites().size());
        assertEquals(COMM_SAT_NAME, retrievedConstellation.getSatellites().get(0).getName());
        assertEquals(IMG_SAT_NAME, retrievedConstellation.getSatellites().get(1).getName());
    }

    @Test
    @DisplayName("Интеграция с SpaceOperationCenterService: создание через сервис")
    void integrationWithService_ShouldWorkCorrectly() {
        // 1. Создаем группировку через сервис
        operationCenter.createAndSaveConstellation(CONSTELLATION_NAME);

        // Проверка: группировка должна быть в репозитории
        assertTrue(repository.containsConstellation(CONSTELLATION_NAME));

        // 2. Добавляем спутники через сервис
        operationCenter.addSatelliteToConstellation(CONSTELLATION_NAME, commSat);
        operationCenter.addSatelliteToConstellation(CONSTELLATION_NAME, imgSat);

        // Проверка: спутники должны быть добавлены
        SatelliteConstellation constellation = repository.getConstellation(CONSTELLATION_NAME);
        assertEquals(2, constellation.getSatellites().size());
    }

    @Test
    @DisplayName("Проверка состояния после активации и выполнения миссий")
    void afterActivationAndMissions_StateShouldBeUpdated() {
        // 1. Подготовка через сервис
        operationCenter.createAndSaveConstellation(CONSTELLATION_NAME);
        operationCenter.addSatelliteToConstellation(CONSTELLATION_NAME, commSat);
        operationCenter.addSatelliteToConstellation(CONSTELLATION_NAME, imgSat);

        // Получаем начальные состояния
        SatelliteConstellation constellation = repository.getConstellation(CONSTELLATION_NAME);
        Satellite commSatFromRepo = constellation.getSatellites().get(0);
        Satellite imgSatFromRepo = constellation.getSatellites().get(1);

        double initialCommBattery = commSatFromRepo.getEnergy().getBatteryLevel();
        double initialImgBattery = imgSatFromRepo.getEnergy().getBatteryLevel();

        // 2. Активация спутников
        operationCenter.activateAllSatellites(CONSTELLATION_NAME);

        // Проверка: спутники должны быть активны
        assertTrue(commSatFromRepo.getState().isActive());
        assertTrue(imgSatFromRepo.getState().isActive());

        // 3. Выполнение миссий
        operationCenter.executeConstellationMission(CONSTELLATION_NAME);

        // Проверка: уровень заряда должен уменьшиться
        assertTrue(commSatFromRepo.getEnergy().getBatteryLevel() < initialCommBattery);
        assertTrue(imgSatFromRepo.getEnergy().getBatteryLevel() < initialImgBattery);

        // Проверка: у ImagingSatellite должно увеличиться количество фото
        assertEquals(1, ((ImagingSatellite) imgSatFromRepo).getPhotosTaken());
    }

    @Test
    @DisplayName("Репозиторий должен содержать все созданные группировки")
    void repository_ShouldContainAllCreatedConstellations() {
        // 1. Создаем несколько группировок
        operationCenter.createAndSaveConstellation(CONSTELLATION_A);
        operationCenter.createAndSaveConstellation(CONSTELLATION_B);
        operationCenter.createAndSaveConstellation(CONSTELLATION_C);

        // 2. Проверка через репозиторий
        assertTrue(repository.containsConstellation(CONSTELLATION_A));
        assertTrue(repository.containsConstellation(CONSTELLATION_B));
        assertTrue(repository.containsConstellation(CONSTELLATION_C));

        // 3. Проверка количества
        assertEquals(3, repository.getAllConstellations().size());
    }
}