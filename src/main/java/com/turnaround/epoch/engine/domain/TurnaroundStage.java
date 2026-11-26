package com.turnaround.epoch.engine.domain;

import java.util.Optional;

public enum TurnaroundStage {
    MANIFEST,
    BAGGAGE,
    LOADSHEET,
    DISPATCH,
    EVENT_BUS,
    PROCESSING;

    public Optional<TurnaroundStage> next() {
        TurnaroundStage[] values = values();
        int idx = this.ordinal();
        if (idx + 1 < values.length) {
            return Optional.of(values[idx + 1]);
        }
        return Optional.empty();
    }
}