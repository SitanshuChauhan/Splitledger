package com.splitledger.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.splitledger.expense.split.SplitCalculator;

/**
 * The pure-Java classes from Blocks 1-2 have no Spring annotations (they don't need to know Spring exists).
 * Here we hand them to Spring as beans, so services can receive them through their constructors.
 */
@Configuration
public class DomainConfig {

    @Bean
    public SplitCalculator splitCalculator() {
        return new SplitCalculator();
    }
}
