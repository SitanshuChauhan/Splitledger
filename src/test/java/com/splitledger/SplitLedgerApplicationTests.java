package com.splitledger;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("h2")   // use the in-memory database, so tests don't need Docker
class SplitLedgerApplicationTests {

    // Passes only if the whole Spring application can start: all beans created, all wiring valid,
    // and the Flyway migrations run cleanly.
    @Test
    void contextLoads() {
    }
}
