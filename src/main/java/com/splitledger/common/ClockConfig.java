package com.splitledger.common;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    // Spring calls this method once at startup and keeps the returned Clock as a "bean".
    // Any class that asks for a Clock in its constructor receives this same object.
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
