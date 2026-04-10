package ru.bmstu.repository;

import org.springframework.stereotype.Repository;
import ru.bmstu.model.constellation.SatelliteConstellation;

import java.util.HashMap;
import java.util.Map;

/**
 * <p> Репозиторий для хранения и управления спутниковыми группировками. </p>
 *
 * <p> Реализует паттерн "Репозиторий" (Repository), предоставляя CRUD операции
 * для работы с группировками. В текущей реализации данные хранятся в памяти
 * в коллекции {@link HashMap}, но в будущем может быть заменен на работу с БД. </p>
 */
@Repository
public class ConstellationRepository {

    /** <p> Хранилище группировок: ключ - название, значение - объект группировки. </p> */
    private final Map<String, SatelliteConstellation> constellations = new HashMap<>();

    /**
     * <p> Добавляет новую группировку в репозиторий. </p>
     *
     * @param constellation группировка для добавления
     * @throws IllegalArgumentException если группировка с таким именем уже существует
     */
    public void addConstellation(SatelliteConstellation constellation) {
        String name = constellation.getConstellationName();
        if (constellations.containsKey(name)) {
            throw new IllegalArgumentException("Группировка с именем '" + name + "' уже существует");
        }
        constellations.put(name, constellation);
        System.out.println("Сохранена группировка: " + name);
    }

    /**
     * <p> Возвращает группировку по её названию. </p>
     *
     * @param name название группировки
     * @return группировка
     * @throws RuntimeException если группировка не найдена
     */
    public SatelliteConstellation getConstellation(String name) {
        SatelliteConstellation constellation = constellations.get(name);
        if (constellation == null) {
            throw new RuntimeException("Группировка не найдена: " + name);
        }
        return constellation;
    }

    /**
     * <p> Возвращает все группировки в виде карты (название -> группировка). </p>
     *
     * @return копия карты со всеми группировками
     */
    public Map<String, SatelliteConstellation> getAllConstellations() {
        return new HashMap<>(constellations);
    }

    /**
     * <p> Проверяет, существует ли группировка с указанным названием. </p>
     *
     * @param name название группировки
     * @return true если группировка существует, false в противном случае
     */
    public boolean containsConstellation(String name) {
        return constellations.containsKey(name);
    }

    /**
     * <p> Удаляет группировку по названию. </p>
     *
     * @param name название группировки для удаления
     */
    public void removeConstellation(String name) {
        if (constellations.containsKey(name)) {
            constellations.remove(name);
            System.out.println("Удалена группировка: " + name);
        }
    }
}