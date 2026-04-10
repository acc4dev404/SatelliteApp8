package ru.bmstu.factory.impl;

import org.springframework.stereotype.Component;
import ru.bmstu.exception.SpaceOperationException;
import ru.bmstu.factory.ISatelliteFactory;
import ru.bmstu.model.satellite.CommunicationSatellite;
import ru.bmstu.model.satellite.Satellite;
import ru.bmstu.param.CommunicationSatelliteParam;
import ru.bmstu.param.SatelliteParam;
import ru.bmstu.param.SatelliteType;

/**
 * <p> Конкретная фабрика для создания спутников связи {@link CommunicationSatellite}. </p>
 *
 * <p> Поддерживает только тип {@link SatelliteType#COMMUNICATION}. </p>
 *
 * <p> Ожидает параметры типа {@link CommunicationSatelliteParam}. </p>
 *
 * <p> Фабрика не хранит параметры - все необходимые значения передаются
 * через объект {@link CommunicationSatelliteParam} при вызове
 * {@link #createSatelliteWithParameter(SatelliteParam)}. </p>
 */
@Component
public class CommunicationSatelliteFactory implements ISatelliteFactory {

    /**
     * {@inheritDoc}
     */
    @Override
    public Satellite createSatelliteWithParameter(SatelliteParam param) {
        if (!(param instanceof CommunicationSatelliteParam)) {
            throw new SpaceOperationException(
                    "CommunicationSatelliteFactory ожидает параметры типа CommunicationSatelliteParam, получен: "
                            + param.getClass().getSimpleName()
            );
        }

        CommunicationSatelliteParam commParam = (CommunicationSatelliteParam) param;

        return new CommunicationSatellite(
                commParam.getName(),
                commParam.getBatteryLevel(),
                commParam.getBandwidth()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isSatelliteTypeSupported(SatelliteType type) {
        return SatelliteType.COMMUNICATION == type;
    }
}