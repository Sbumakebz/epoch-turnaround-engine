package com.turnaround.epoch.engine.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.turnaround.epoch.engine.application.port.in.ComponentQueryUseCase;
import com.turnaround.epoch.engine.application.port.in.SeedTurnaroundUseCase;
import com.turnaround.epoch.engine.application.dto.ComponentRow;
import com.turnaround.epoch.engine.application.dto.SeedTurnaroundRequest;
import com.turnaround.epoch.engine.application.dto.SeedTurnaroundResponse;
import com.turnaround.epoch.engine.application.dto.SeededStage;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TurnaroundAdminController.class)
class TurnaroundAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeedTurnaroundUseCase seedTurnaroundUseCase;

    @MockitoBean
    private ComponentQueryUseCase componentQueryUseCase;

    @Test
    void seedsTurnaroundAndReturnsCreatedStages() throws Exception {
        Instant pushback = Instant.parse("2026-11-23T14:30:00Z");
        SeedTurnaroundResponse response = new SeedTurnaroundResponse(
                "SA-402",
                pushback,
                List.of(
                        new SeededStage(UUID.randomUUID(), "MANIFEST", 1, "PENDING", 20, pushback.minusSeconds(70)),
                        new SeededStage(UUID.randomUUID(), "BAGGAGE", 2, "WAITING_UPSTREAM", 180, pushback.minusSeconds(30)),
                        new SeededStage(UUID.randomUUID(), "LOADSHEET", 3, "WAITING_UPSTREAM", 60, pushback.minusSeconds(10))
                )
        );

        when(seedTurnaroundUseCase.seedTurnaround(any(SeedTurnaroundRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/turnarounds/seed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                      "flightNumber": "SA-402",
                      "pushbackInSeconds": 120,
                      "baggageUnits": 180,
                      "loadsheetUnits": 60
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.flightNumber").value("SA-402"))
                .andExpect(jsonPath("$.stages.length()").value(3))
                .andExpect(jsonPath("$.stages[0].stageName").value("MANIFEST"));
    }

    @Test
    void listsFlightComponents() throws Exception {
        when(componentQueryUseCase.findComponentsByFlightNumber("SA-402"))
                .thenReturn(List.of(new ComponentRow(
                        UUID.randomUUID(),
                        "SA-402",
                        "BAGGAGE",
                        2,
                        "IN_PROGRESS",
                        100,
                        180,
                        24.5,
                        "JNB",
                        "ULD-601",
                        "14:04:55",
                        "Baggage screened",
                        "worker-B",
                        4L,
                        Instant.parse("2026-11-23T14:05:00Z"),
                        Instant.parse("2026-11-23T14:30:00Z"),
                        Instant.parse("2026-11-23T14:28:00Z")
                )));

        mockMvc.perform(get("/api/v1/turnarounds/SA-402/components"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stageName").value("BAGGAGE"))
                .andExpect(jsonPath("$[0].lastCompletedUnit").value(100))
                .andExpect(jsonPath("$[0].leaseEpoch").value(4));
    }
}
