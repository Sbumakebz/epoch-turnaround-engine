package com.turnaround.epoch.engine.adapter.in.web;

import com.turnaround.epoch.engine.application.port.in.ComponentQueryUseCase;
import com.turnaround.epoch.engine.application.port.in.SeedTurnaroundUseCase;
import com.turnaround.epoch.engine.application.dto.ComponentRow;
import com.turnaround.epoch.engine.application.dto.SeedTurnaroundRequest;
import com.turnaround.epoch.engine.application.dto.SeedTurnaroundResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/turnarounds")
public class TurnaroundAdminController {

    private final SeedTurnaroundUseCase seedTurnaroundUseCase;
    private final ComponentQueryUseCase componentQueryUseCase;

    public TurnaroundAdminController(
            SeedTurnaroundUseCase seedTurnaroundUseCase,
            ComponentQueryUseCase componentQueryUseCase) {
        this.seedTurnaroundUseCase = seedTurnaroundUseCase;
        this.componentQueryUseCase = componentQueryUseCase;
    }

    @PostMapping("/seed")
    @ResponseStatus(HttpStatus.CREATED)
    public SeedTurnaroundResponse seed(@RequestBody(required = false) SeedTurnaroundRequest request) {
        return seedTurnaroundUseCase.seedTurnaround(request == null
                ? new SeedTurnaroundRequest("SA-402", 120, 180, 60)
                : request);
    }

    @GetMapping("/{flightNumber}/components")
    public List<ComponentRow> listComponents(@PathVariable String flightNumber) {
        return componentQueryUseCase.findComponentsByFlightNumber(flightNumber);
    }
}
