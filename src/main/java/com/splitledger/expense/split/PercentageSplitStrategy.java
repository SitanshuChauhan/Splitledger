package com.splitledger.expense.split;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 1000.00 with 50% / 30% / 20% -> 500.00, 300.00, 200.00. Percentages must add up to exactly 100. */
public class PercentageSplitStrategy implements SplitStrategy {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public Map<Long, BigDecimal> split(BigDecimal total, List<SplitInput> inputs) {
        BigDecimal percentSum = BigDecimal.ZERO;
        for (SplitInput input : inputs) {
            BigDecimal percent = input.value();
            if (percent == null || percent.signum() < 0) {
                throw new InvalidSplitException("Every participant needs a percentage of 0 or more");
            }
            percentSum = percentSum.add(percent);
        }
        if (percentSum.compareTo(HUNDRED) != 0) {
            throw new InvalidSplitException("Percentages must add up to 100, but they add up to " + percentSum);
        }

        Map<Long, BigDecimal> shares = new LinkedHashMap<>();
        for (SplitInput input : inputs) {
            BigDecimal share = total.multiply(input.value()).divide(HUNDRED);
            shares.put(input.userId(), MoneyRounding.floorToCents(share));
        }
        MoneyRounding.distributeRemainder(total, shares);
        return shares;
    }
}
