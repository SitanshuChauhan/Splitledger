package com.splitledger.expense.split;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Each person states their own amount; the amounts must add up to the total exactly. */
public class ExactSplitStrategy implements SplitStrategy {

    @Override
    public Map<Long, BigDecimal> split(BigDecimal total, List<SplitInput> inputs) {
        Map<Long, BigDecimal> shares = new LinkedHashMap<>();
        BigDecimal sum = BigDecimal.ZERO;
        for (SplitInput input : inputs) {
            BigDecimal amount = input.value();
            if (amount == null || amount.signum() < 0) {
                throw new InvalidSplitException("Every participant needs an amount of 0 or more");
            }
            if (amount.scale() > 2) {
                throw new InvalidSplitException("Amounts can have at most 2 decimal places: " + amount);
            }
            shares.put(input.userId(), amount.setScale(2));
            sum = sum.add(amount);
        }
        if (sum.compareTo(total) != 0) {
            throw new InvalidSplitException("Exact amounts must add up to " + total + ", but they add up to " + sum);
        }
        return shares;
    }
}
