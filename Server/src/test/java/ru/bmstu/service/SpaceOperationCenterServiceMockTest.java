package ru.bmstu.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bmstu.exception.SpaceOperationException;
import ru.bmstu.factory.impl.CommunicationSatelliteFactory;
import ru.bmstu.model.constellation.SatelliteConstellation;
import ru.bmstu.model.satellite.Satellite;
import ru.bmstu.param.CommunicationSatelliteParam;
import ru.bmstu.repository.ConstellationRepository;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * <p> Мок-тесты для SpaceOperationCenterService. </p>
 *
 * <p> Проверяет вызовы методов сервиса с использованием Mockito. </p>
 */

@ExtendWith(MockitoExtension.class)
@DisplayName("Мок-тесты SpaceOperationCenterService")
class SpaceOperationCenterServiceMockTest {

    private static final String CONSTELLATION_NAME = "Тест-группировка";
    private static final String COMMUNICATION_SATELLITE_NAME = "Тест-связь";
    private static final double TEST_BATTERY = 0.9;
    private static final double TEST_BANDWIDTH = 500.0;

    @Mock
    private ConstellationRepository repository;

    @Mock
    private SatelliteConstellation constellation;

    @InjectMocks
    private ConstellationService service;

    private Satellite testSatellite;

    @BeforeEach
    void setUp() {
        // Создаем тестовый спутник через фабрику
        CommunicationSatelliteFactory factory = new CommunicationSatelliteFactory();
        testSatellite = factory.createSatelliteWithParameter(
                new CommunicationSatelliteParam(COMMUNICATION_SATELLITE_NAME, TEST_BATTERY, TEST_BANDWIDTH)
        );
    }

    @Test
    @DisplayName("createAndSaveConstellation должен создавать и сохранять группировку")
    void createAndSaveConstellation_ShouldCreateAndSave() {
        // Act
        service.createAndSaveConstellation(CONSTELLATION_NAME);

        // Assert
        verify(repository, times(1)).addConstellation(any(SatelliteConstellation.class));
        verify(repository, never()).getConstellation(anyString());
    }

    @Test
    @DisplayName("addSatelliteToConstellation должен добавлять спутник в группировку")
    void addSatelliteToConstellation_ShouldAddSatellite() {
        // Arrange
        when(repository.getConstellation(CONSTELLATION_NAME)).thenReturn(constellation);

        // Act
        service.addSatelliteToConstellation(CONSTELLATION_NAME, testSatellite);

        // Assert
        verify(repository, times(1)).getConstellation(CONSTELLATION_NAME);
        verify(constellation, times(1)).addSatellite(testSatellite);
    }

    @Test
    @DisplayName("executeConstellationMission должен выполнять миссии группировки")
    void executeConstellationMission_ShouldExecuteMissions() {
        // Arrange
        when(repository.getConstellation(CONSTELLATION_NAME)).thenReturn(constellation);

        // Act
        service.executeConstellationMission(CONSTELLATION_NAME);

        // Assert
        verify(repository, times(1)).getConstellation(CONSTELLATION_NAME);
        verify(constellation, times(1)).executeAllMissions();
    }

    @Test
    @DisplayName("activateAllSatellites должен активировать все спутники")
    void activateAllSatellites_ShouldActivateAllSatellites() {
        // Arrange
        when(repository.getConstellation(CONSTELLATION_NAME)).thenReturn(constellation);
        List<Satellite> satellites = Collections.singletonList(testSatellite);
        when(constellation.getSatellites()).thenReturn(satellites);

        // Act
        service.activateAllSatellites(CONSTELLATION_NAME);

        // Assert
        verify(repository, times(1)).getConstellation(CONSTELLATION_NAME);
        verify(constellation, times(1)).getSatellites();
    }

    @Test
    @DisplayName("showConstellationStatus должен показывать статус группировки")
    void showConstellationStatus_ShouldShowStatus() {
        // Arrange
        when(repository.getConstellation(CONSTELLATION_NAME)).thenReturn(constellation);

        // Настраиваем мок для возврата списка спутников
        List<Satellite> satellites = Collections.singletonList(testSatellite);
        when(constellation.getSatellites()).thenReturn(satellites);

        // Act
        service.showConstellationStatus(CONSTELLATION_NAME);

        // Assert
        verify(repository, times(1)).getConstellation(CONSTELLATION_NAME);
        verify(constellation, times(1)).getSatellites(); // 2 вызова: для получения размера и для итерации
    }

    @Test
    @DisplayName("addSatelliteToConstellation с null спутником должен выбрасывать SpaceOperationException")
    void addSatelliteToConstellation_WithNullSatellite_ShouldThrowException() {
        // Arrange
        when(repository.getConstellation(CONSTELLATION_NAME)).thenReturn(constellation);

        // Act & Assert - проверяем, что метод выбрасывает исключение
        SpaceOperationException exception = assertThrows(
                SpaceOperationException.class,
                () -> service.addSatelliteToConstellation(CONSTELLATION_NAME, null)
        );

        // Проверяем сообщение исключения
        assertEquals("Спутник не может быть null", exception.getMessage());

        // Assert - проверяем, что addSatellite НЕ вызывался
        verify(repository, times(1)).getConstellation(CONSTELLATION_NAME);
        verify(constellation, never()).addSatellite(any());
    }
}