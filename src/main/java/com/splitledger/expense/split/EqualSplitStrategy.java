package com.splitledger.expense.split;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 100.00 between 3 people -> 33.34, 33.33, 33.33. */
public class EqualSplitStrategy implements SplitStrategy {

    @Override
    public Map<Long, BigDecimal> split(BigDecimal total, List<SplitInput> inputs) {
        BigDecimal people = BigDecimal.valueOf(inputs.size());
        BigDecimal baseShare = total.divide(people, 2, RoundingMode.DOWN);

        Map<Long, BigDecimal> shares = new LinkedHashMap<>();
        for (SplitInput input : inputs) {
            shares.put(input.userId(), baseShare);
        }
        MoneyRounding.distributeRemainder(total, shares);
        return shares;
    }
}
