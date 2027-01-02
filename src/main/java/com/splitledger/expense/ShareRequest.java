package com.splitledger.expense;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

/** One participant. value: leave out for EQUAL, a percentage for PERCENTAGE, an amount for EXACT. */
public record ShareRequest(@NotNull Long userId, BigDecimal value) {
}
