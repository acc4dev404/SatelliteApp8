package ru.bmstu.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.bmstu.model.constellation.SatelliteConstellation;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * <p> Юнит-тесты для ConstellationRepository. </p>
 *
 * <p> Тестирует все методы репозитория изолированно, без Spring-контекста.
 * Проверяет позитивные и негативные сценарии, граничные случаи. </p>
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Юнит-тесты ConstellationRepository")
class ConstellationRepositoryUnitTest {

    private static final String CONSTELLATION_NAME_1 = "Орбита-1";
    private static final String CONSTELLATION_NAME_2 = "Орбита-2";
    private static final String NON_EXISTENT_CONSTELLATION = "Несуществующая";

    private ConstellationRepository repository;
    private SatelliteConstellation constellation1;
    private SatelliteConstellation constellation2;

    @BeforeEach
    void setUp() {
        repository = new ConstellationRepository();
        constellation1 = new SatelliteConstellation(CONSTELLATION_NAME_1);
        constellation2 = new SatelliteConstellation(CONSTELLATION_NAME_2);
    }

    @Test
    @DisplayName("Добавление группировки должно сохранять её в репозитории")
    void addConstellation_ShouldSaveConstellation() {
        // Act
        repository.addConstellation(constellation1);

        // Assert
        assertTrue(repository.containsConstellation(CONSTELLATION_NAME_1));
        assertEquals(constellation1, repository.getConstellation(CONSTELLATION_NAME_1));
    }

    @Test
    @DisplayName("Добавление нескольких группировок должно сохранять все")
    void addConstellation_ShouldSaveMultipleConstellations() {
        // Act
        repository.addConstellation(constellation1);
        repository.addConstellation(constellation2);

        // Assert
        assertEquals(2, repository.getAllConstellations().size());
        assertTrue(repository.containsConstellation(CONSTELLATION_NAME_1));
        assertTrue(repository.containsConstellation(CONSTELLATION_NAME_2));
    }

    @Test
    @DisplayName("Получение существующей группировки должно возвращать её")
    void getConstellation_WithExistingName_ShouldReturnConstellation() {
        // Arrange
        repository.addConstellation(constellation1);

        // Act
        SatelliteConstellation result = repository.getConstellation(CONSTELLATION_NAME_1);

        // Assert
        assertNotNull(result);
        assertEquals(CONSTELLATION_NAME_1, result.getConstellationName());
    }

    @Test
    @DisplayName("Получение несуществующей группировки должно выбрасывать исключение")
    void getConstellation_WithNonExistentName_ShouldThrowException() {
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> repository.getConstellation(NON_EXISTENT_CONSTELLATION));

        assertTrue(exception.getMessage().contains("Группировка не найдена"));
    }

    @Test
    @DisplayName("containsConstellation должен возвращать true для существующей группировки")
    void containsConstellation_WithExistingName_ShouldReturnTrue() {
        // Arrange
        repository.addConstellation(constellation1);

        // Act & Assert
        assertTrue(repository.containsConstellation(CONSTELLATION_NAME_1));
    }

    @Test
    @DisplayName("containsConstellation должен возвращать false для несуществующей группировки")
    void containsConstellation_WithNonExistentName_ShouldReturnFalse() {
        // Act & Assert
        assertFalse(repository.containsConstellation(NON_EXISTENT_CONSTELLATION));
    }

    @Test
    @DisplayName("getAllConstellations должен возвращать все добавленные группировки")
    void getAllConstellations_ShouldReturnAllConstellations() {
        // Arrange
        repository.addConstellation(constellation1);
        repository.addConstellation(constellation2);

        // Act
        Map<String, SatelliteConstellation> result = repository.getAllConstellations();

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsKey(CONSTELLATION_NAME_1));
        assertTrue(result.containsKey(CONSTELLATION_NAME_2));
    }

    @Test
    @DisplayName("Удаление существующей группировки должно удалять её")
    void removeConstellation_WithExistingName_ShouldRemoveConstellation() {
        // Arrange
        repository.addConstellation(constellation1);

        // Act
        repository.removeConstellation(CONSTELLATION_NAME_1);

        // Assert
        assertFalse(repository.containsConstellation(CONSTELLATION_NAME_1));
    }

    @Test
    @DisplayName("Удаление несуществующей группировки не должно влиять на репозиторий")
    void removeConstellation_WithNonExistentName_ShouldNotAffectRepository() {
        // Arrange
        repository.addConstellation(constellation1);
        int initialSize = repository.getAllConstellations().size();

        // Act
        repository.removeConstellation(NON_EXISTENT_CONSTELLATION);

        // Assert
        assertEquals(initialSize, repository.getAllConstellations().size());
        assertTrue(repository.containsConstellation(CONSTELLATION_NAME_1));
    }
}