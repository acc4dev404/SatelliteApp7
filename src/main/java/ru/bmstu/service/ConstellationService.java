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

/**
 * <p> Сервис для управления спутниковыми группировками. </p>
 *
 * <p> Предоставляет операции для работы со спутниковыми группировками:
 * создание, добавление спутников, активация, выполнение миссий, просмотр статуса. </p>
 */
@Service
public class ConstellationService {

    /** Репозиторий для хранения группировок. */
    private final ConstellationRepository repository;

    /**
     * Конструктор с внедрением зависимости репозитория.
     *
     * @param repository репозиторий группировок
     */
    public ConstellationService(ConstellationRepository repository) {
        this.repository = repository;
    }

    /**
     * Создает новую группировку и сохраняет её в репозитории.
     *
     * @param name название группировки
     */
    @LogExecutionTime(threshold = 50)
    public void createAndSaveConstellation(String name) {
        SatelliteConstellation constellation = new SatelliteConstellation(name);
        repository.addConstellation(constellation);
    }

    /**
     * Добавляет спутник в указанную группировку.
     *
     * @param constellationName название группировки
     * @param satellite спутник для добавления
     */
    @LogExecutionTime
    public void addSatelliteToConstellation(String constellationName, Satellite satellite) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        if (satellite == null) {
            throw new SpaceOperationException("Спутник не может быть null");
        }
        constellation.addSatellite(satellite);
        System.out.println("Добавлен спутник " + satellite.getName() + " в группировку " + constellationName);
    }

    /**
     * Выполняет миссии всех спутников в указанной группировке.
     *
     * @param constellationName название группировки
     */
    @LogExecutionTime(threshold = 100)
    public void executeConstellationMission(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== ВЫПОЛНЕНИЕ МИССИЙ ДЛЯ ГРУППИРОВКИ: " + constellationName + " ===");
        constellation.executeAllMissions();
    }

    /**
     * Активирует все спутники в указанной группировке.
     *
     * @param constellationName название группировки
     */
    @LogExecutionTime
    public void activateAllSatellites(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== АКТИВАЦИЯ СПУТНИКОВ В ГРУППИРОВКЕ: " + constellationName + " ===");

        for (Satellite satellite : constellation.getSatellites()) {
            satellite.activate();
        }
    }

    /**
     * Отображает статус всех спутников в указанной группировке.
     *
     * @param constellationName название группировки
     */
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

    /**
     * Возвращает статус группировки в виде DTO.
     *
     * @param constellationName название группировки
     * @return DTO со статусом группировки
     */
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
     * Возвращает все группировки из репозитория.
     *
     * @return карта группировок
     */
    public Map<String, SatelliteConstellation> getAllConstellations() {
        return repository.getAllConstellations();
    }
}