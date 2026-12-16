package com.splitledger.common;

import java.time.Clock;
import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final Clock clock;

    // Constructor injection: Spring sees that this class needs a Clock,
    // finds the Clock bean from ClockConfig, and passes it in.
    public HealthController(Clock clock) {
        this.clock = clock;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("UP", "splitledger", Instant.now(clock));
    }
}
