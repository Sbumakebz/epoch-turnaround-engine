package com.turnaround.epoch.engine.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EngineConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

}