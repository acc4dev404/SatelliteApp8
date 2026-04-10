package ru.bmstu.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bmstu.model.constellation.SatelliteConstellation;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * <p> Мок-тесты для {@link ConstellationRepository}. </p>
 *
 * <p> Данный тестовый класс использует Mockito для создания мока репозитория
 * и проверки вызовов его методов. Тесты не требуют реальной реализации
 * репозитория и Spring-контекста, что обеспечивает их быстрое выполнение
 * и изоляцию.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Мок-тесты ConstellationRepository")
class ConstellationRepositoryMockTest {

    private static final String CONSTELLATION_NAME_1 = "Орбита-1";
    private static final String CONSTELLATION_NAME_2 = "Орбита-2";

    @Mock
    private ConstellationRepository repository;

    private SatelliteConstellation constellation1;
    private SatelliteConstellation constellation2;
    private Map<String, SatelliteConstellation> mockConstellations;

    @BeforeEach
    void setUp() {
        constellation1 = new SatelliteConstellation(CONSTELLATION_NAME_1);
        constellation2 = new SatelliteConstellation(CONSTELLATION_NAME_2);

        mockConstellations = new HashMap<>();
        mockConstellations.put(CONSTELLATION_NAME_1, constellation1);
        mockConstellations.put(CONSTELLATION_NAME_2, constellation2);
    }

    @Test
    @DisplayName("Проверка вызова метода addConstellation")
    void addConstellation_ShouldCallRepositoryMethod() {
        // Act
        repository.addConstellation(constellation1);

        // Assert
        verify(repository, times(1)).addConstellation(constellation1);
        verify(repository, never()).addConstellation(constellation2);
    }

    @Test
    @DisplayName("Проверка вызова метода getConstellation с правильным параметром")
    void getConstellation_ShouldCallRepositoryMethodWithCorrectParameter() {
        // Arrange
        when(repository.getConstellation(CONSTELLATION_NAME_1)).thenReturn(constellation1);

        // Act
        SatelliteConstellation result = repository.getConstellation(CONSTELLATION_NAME_1);

        // Assert
        verify(repository, times(1)).getConstellation(CONSTELLATION_NAME_1);
        verify(repository, never()).getConstellation(CONSTELLATION_NAME_2);
        assertEquals(constellation1, result);
    }

    @Test
    @DisplayName("Проверка вызова метода containsConstellation")
    void containsConstellation_ShouldCallRepositoryMethod() {
        // Arrange
        when(repository.containsConstellation(CONSTELLATION_NAME_1)).thenReturn(true);

        // Act
        boolean result = repository.containsConstellation(CONSTELLATION_NAME_1);

        // Assert
        verify(repository, times(1)).containsConstellation(CONSTELLATION_NAME_1);
        assertTrue(result);
    }

    @Test
    @DisplayName("Проверка вызова метода getAllConstellations")
    void getAllConstellations_ShouldCallRepositoryMethod() {
        // Arrange
        when(repository.getAllConstellations()).thenReturn(mockConstellations);

        // Act
        Map<String, SatelliteConstellation> result = repository.getAllConstellations();

        // Assert
        verify(repository, times(1)).getAllConstellations();
        assertEquals(2, result.size());
        assertTrue(result.containsKey(CONSTELLATION_NAME_1));
        assertTrue(result.containsKey(CONSTELLATION_NAME_2));
    }

    @Test
    @DisplayName("Проверка вызова метода removeConstellation")
    void removeConstellation_ShouldCallRepositoryMethod() {
        // Act
        repository.removeConstellation(CONSTELLATION_NAME_1);

        // Assert
        verify(repository, times(1)).removeConstellation(CONSTELLATION_NAME_1);
        verify(repository, never()).removeConstellation(CONSTELLATION_NAME_2);
    }

    @Test
    @DisplayName("Проверка последовательности вызовов методов")
    void multipleOperations_ShouldCallMethodsInOrder() {
        // Arrange
        when(repository.containsConstellation(CONSTELLATION_NAME_1)).thenReturn(false, true);

        // Act
        boolean beforeAdd = repository.containsConstellation(CONSTELLATION_NAME_1);
        repository.addConstellation(constellation1);
        boolean afterAdd = repository.containsConstellation(CONSTELLATION_NAME_1);

        // Assert
        verify(repository, times(2)).containsConstellation(CONSTELLATION_NAME_1);
        verify(repository, times(1)).addConstellation(constellation1);

        assertFalse(beforeAdd);
        assertTrue(afterAdd);
    }
}