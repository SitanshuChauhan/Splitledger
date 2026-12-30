package com.splitledger.expense.split;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/** Small helpers for working with money as BigDecimal with 2 decimal places (paise / cents). */
final class MoneyRounding {

    static final BigDecimal ONE_CENT = new BigDecimal("0.01");

    private MoneyRounding() {
    }

    /** Cut (not round) to 2 decimals: 33.3333 -> 33.33. Cutting never overshoots the total. */
    static BigDecimal floorToCents(BigDecimal value) {
        return value.setScale(2, RoundingMode.DOWN);
    }

    /**
     * After cutting every share down, a few cents are left over (100.00 / 3 = 33.33 x 3 = 99.99).
     * Hand those cents out one at a time, in input order, so the shares add up to the total exactly.
     */
    static void distributeRemainder(BigDecimal total, Map<Long, BigDecimal> shares) {
        BigDecimal assigned = shares.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remainder = total.subtract(assigned);
        for (Long userId : shares.keySet()) {
            if (remainder.signum() <= 0) {
                break;
            }
            shares.put(userId, shares.get(userId).add(ONE_CENT));
            remainder = remainder.subtract(ONE_CENT);
        }
    }
}
