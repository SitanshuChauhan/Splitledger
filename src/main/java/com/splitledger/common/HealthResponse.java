package com.splitledger.common;

import java.time.Instant;

// A record is an immutable data holder. Spring turns it into JSON automatically:
// {"status":"UP","service":"splitledger","timestamp":"2026-11-05T10:00:00Z"}
public record HealthResponse(String status, String service, Instant timestamp) {
}
