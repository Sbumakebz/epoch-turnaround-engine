package com.turnaround.epoch.engine.adapter.in.scheduler;

import com.turnaround.epoch.engine.application.port.in.ComponentProcessingUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TurnaroundComponentWorker {

    private final ComponentProcessingUseCase componentProcessingUseCase;
    private final String workerId;

    public TurnaroundComponentWorker(
            ComponentProcessingUseCase componentProcessingUseCase,
            @Value("${turnaround.worker.id:${random.uuid}}") String workerId) {
        this.componentProcessingUseCase = componentProcessingUseCase;
        this.workerId = workerId;
    }

    @Scheduled(fixedDelayString = "${turnaround.worker.poll-interval-ms:250}")
    public void pollAndProcess() {
        componentProcessingUseCase.processNext(workerId);
    }
}