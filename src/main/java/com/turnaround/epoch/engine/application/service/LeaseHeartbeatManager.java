package com.turnaround.epoch.engine.application.service;

import com.turnaround.epoch.engine.application.port.out.ComponentLeaseStore;
import jakarta.annotation.PreDestroy;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LeaseHeartbeatManager {

    private static final Logger log = LoggerFactory.getLogger(LeaseHeartbeatManager.class);

    private final ComponentLeaseStore leaseStore;
    private final Clock clock;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(
            2,
            r -> {
                Thread t = new Thread(r, "lease-heartbeat-scheduler");
                t.setDaemon(true);
                return t;
            }
    );

    public LeaseHeartbeatManager(ComponentLeaseStore leaseStore, Clock clock) {
        this.leaseStore = leaseStore;
        this.clock = clock;
    }

    public LeaseHandle startHeartbeat(
            UUID componentId,
            String workerId,
            long leaseEpoch,
            Duration heartbeatInterval,
            Duration leaseDuration) {
        AtomicBoolean leaseStillValid = new AtomicBoolean(true);

        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(() -> {
            if (!leaseStillValid.get()) {
                return;
            }
            Instant now = clock.instant();
            Instant nextExpiry = now.plus(leaseDuration);
            boolean extended = leaseStore.extendLease(componentId, workerId, leaseEpoch, now, nextExpiry);
            if (!extended) {
                leaseStillValid.set(false);
                log.warn(
                        "Lost lease heartbeat for componentId={}, workerId={}, epoch={}",
                        componentId,
                        workerId,
                        leaseEpoch
                );
            }
        }, heartbeatInterval.toMillis(), heartbeatInterval.toMillis(), TimeUnit.MILLISECONDS);

        return new LeaseHandle(leaseStillValid, future);
    }

    @PreDestroy
    public void shutdown() {
        scheduler.shutdownNow();
    }

    public record LeaseHandle(AtomicBoolean leaseStillValid, ScheduledFuture<?> future) implements AutoCloseable {
        public boolean isValid() {
            return leaseStillValid.get();
        }

        public void markLost() {
            leaseStillValid.set(false);
        }

        @Override
        public void close() {
            future.cancel(false);
        }
    }
}
