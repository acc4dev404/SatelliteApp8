package ru.bmstu.service.satellite.impl;

import org.springframework.stereotype.Service;
import ru.bmstu.exception.SpaceOperationException;
import ru.bmstu.factory.impl.CommunicationSatelliteFactory;
import ru.bmstu.factory.impl.ImagingSatelliteFactory;
import ru.bmstu.model.satellite.Satellite;
import ru.bmstu.param.CommunicationSatelliteParam;
import ru.bmstu.param.ImagingSatelliteParam;
import ru.bmstu.param.SatelliteParam;
import ru.bmstu.service.satellite.ISatelliteService;

/**
 * <p> Реализация сервиса для создания спутников. </p>
 *
 * <p> Внедряет список всех доступных фабрик и выбирает подходящую
 * на основе типа спутника из параметров. </p>
 *
 * <p> Принцип работы: </p>
 * <ol>
 *   <li> Получает тип спутника из {@link SatelliteParam} </li>
 *   <li> Перебирает все доступные фабрики в поисках поддерживающей данный тип </li>
 *   <li> Делегирует создание найденной фабрике </li>
 *   <li> Если фабрика не найдена - выбрасывает исключение </li>
 * </ol>
 */
@Service
public class SatelliteService implements ISatelliteService {

    /** Фабрика для создания спутников связи. */
    private final CommunicationSatelliteFactory communicationFactory;

    /** Фабрика для создания спутников ДЗЗ. */
    private final ImagingSatelliteFactory imagingFactory;

    /**
     * <p> Конструктор с внедрением конкретных фабрик. </p>
     * <p> Spring автоматически создаст экземпляры фабрик и передаст их в конструктор. </p>
     *
     * @param communicationFactory фабрика спутников связи
     * @param imagingFactory фабрика спутников ДЗЗ
     */
    public SatelliteService(CommunicationSatelliteFactory communicationFactory,
                                ImagingSatelliteFactory imagingFactory) {
        this.communicationFactory = communicationFactory;
        this.imagingFactory = imagingFactory;
    }

    @Override
    public Satellite createSatellite(SatelliteParam param) {

        if (param instanceof CommunicationSatelliteParam) {
            return communicationFactory.createSatelliteWithParameter(param);
        } else if (param instanceof ImagingSatelliteParam) {
            return imagingFactory.createSatelliteWithParameter(param);
        }

        throw new SpaceOperationException( "Неподдерживаемый тип параметров: " + param.getClass().getSimpleName() );
    }
}