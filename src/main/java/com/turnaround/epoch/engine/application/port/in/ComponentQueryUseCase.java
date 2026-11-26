package com.turnaround.epoch.engine.application.port.in;

import com.turnaround.epoch.engine.application.dto.ComponentRow;
import java.util.List;

public interface ComponentQueryUseCase {

    List<ComponentRow> findComponentsByFlightNumber(String flightNumber);
}
