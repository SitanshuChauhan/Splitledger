package com.splitledger.expense.split;

import java.math.BigDecimal;

/**
 * One participant in a split.
 * value means: ignored for EQUAL, a percentage for PERCENTAGE (e.g. 25.5), an amount for EXACT (e.g. 120.00).
 */
public record SplitInput(Long userId, BigDecimal value) {

    public static SplitInput of(Long userId) {
        return new SplitInput(userId, null);
    }

    public static SplitInput of(Long userId, String value) {
        return new SplitInput(userId, new BigDecimal(value));
    }
}
