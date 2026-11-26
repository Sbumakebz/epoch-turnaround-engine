package com.turnaround.epoch.engine.adapter.in.web;

import com.turnaround.epoch.engine.application.dto.ComponentRow;
import com.turnaround.epoch.engine.application.port.in.ComponentQueryUseCase;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/turnaround")
public class TurnaroundQueryController {

    private final ComponentQueryUseCase componentQueryUseCase;

    public TurnaroundQueryController(ComponentQueryUseCase componentQueryUseCase) {
        this.componentQueryUseCase = componentQueryUseCase;
    }

    public record ComponentDto(
            UUID componentId,
            String flightNumber,
            String stageName,
            String status,
            long leaseEpoch,
            String leaseOwner,
            int lastCompletedUnit,
            int totalUnits,
            Double weightKg,
            String destination,
            String uldId,
            String lastScanTimestamp,
            String currentAction
    ) {}

    public record SummaryDto(
            int totalBags,
            int bagsInBaggage
    ) {}

    public record TurnaroundResponseDto(
            String flightNumber,
            List<ComponentDto> components,
            SummaryDto summary
    ) {}

    @GetMapping("/{flightNumber}")
    public TurnaroundResponseDto getTurnaround(@PathVariable String flightNumber) {
        List<ComponentRow> rows = componentQueryUseCase.findComponentsByFlightNumber(flightNumber);

        List<ComponentDto> dtos = rows.stream()
                .map(r -> new ComponentDto(
                        r.componentId(),
                        r.flightNumber(),
                        r.stageName(),
                        r.status(),
                        r.leaseEpoch(),
                        r.leaseOwner(),
                        r.lastCompletedUnit(),
                        r.totalUnits(),
                        r.weightKg(),
                        r.destination(),
                        r.uldId(),
                        r.lastScanTimestamp(),
                        r.currentAction()
                ))
                .toList();

        int baggageCount = (int) dtos.stream()
                .filter(c -> "BAGGAGE".equals(c.stageName()))
                .count();

        return new TurnaroundResponseDto(
                flightNumber,
                dtos,
                new SummaryDto(dtos.size(), baggageCount)
        );
    }
}