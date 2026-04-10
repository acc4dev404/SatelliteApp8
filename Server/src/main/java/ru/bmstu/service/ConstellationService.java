package ru.bmstu.service;

import org.springframework.stereotype.Service;
import ru.bmstu.annotation.LogExecutionTime;
import ru.bmstu.dto.ConstellationStatusResponse;
import ru.bmstu.exception.SpaceOperationException;
import ru.bmstu.model.constellation.SatelliteConstellation;
import ru.bmstu.model.satellite.Satellite;
import ru.bmstu.repository.ConstellationRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConstellationService {

    private final ConstellationRepository repository;  // ← Это поле должно быть!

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
        System.out.println("Добавлен спутник " + satellite.getName() + " в группировку " + constellationName);
    }

    @LogExecutionTime(threshold = 100)
    public void executeConstellationMission(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== ВЫПОЛНЕНИЕ МИССИЙ ДЛЯ ГРУППИРОВКИ: " + constellationName + " ===");
        constellation.executeAllMissions();
    }

    @LogExecutionTime
    public void activateAllSatellites(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== АКТИВАЦИЯ СПУТНИКОВ В ГРУППИРОВКЕ: " + constellationName + " ===");

        for (Satellite satellite : constellation.getSatellites()) {
            satellite.activate();
        }
    }

    @LogExecutionTime
    public void showConstellationStatus(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== СТАТУС ГРУППИРОВКИ: " + constellationName + " ===");

        List<Satellite> satellites = constellation.getSatellites();
        System.out.println("Количество спутников: " + satellites.size());

        for (Satellite satellite : satellites) {
            System.out.println(satellite.getState());
        }
    }

    @LogExecutionTime
    public ConstellationStatusResponse getConstellationStatus(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        List<Satellite> satellites = constellation.getSatellites();

        Map<String, String> statuses = satellites.stream()
                .collect(Collectors.toMap(
                        Satellite::getName,
                        s -> s.getState().getStatusMessage()
                ));

        Map<String, Double> batteryLevels = satellites.stream()
                .collect(Collectors.toMap(
                        Satellite::getName,
                        s -> s.getEnergy().getBatteryLevel()
                ));

        return new ConstellationStatusResponse(
                constellationName,
                satellites.size(),
                statuses,
                batteryLevels
        );
    }

    /**
     * <p> Удаляет спутник из группировки. </p>
     *
     * @param constellationName название группировки
     * @param satelliteName имя спутника
     * @return true если спутник удален, false если не найден
     */
    @LogExecutionTime
    public boolean removeSatelliteFromConstellation(String constellationName, String satelliteName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        return constellation.removeSatellite(satelliteName);
    }

    public Map<String, SatelliteConstellation> getAllConstellations() {
        return repository.getAllConstellations();
    }

    public SatelliteConstellation getConstellation(String name) {
        return repository.getConstellation(name);
    }
}