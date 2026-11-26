package com.turnaround.epoch.engine.application.port.in;

import com.turnaround.epoch.engine.application.dto.SeedTurnaroundRequest;
import com.turnaround.epoch.engine.application.dto.SeedTurnaroundResponse;

public interface SeedTurnaroundUseCase {

    SeedTurnaroundResponse seedTurnaround(SeedTurnaroundRequest request);
}
