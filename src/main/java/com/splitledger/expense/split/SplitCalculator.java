package com.splitledger.expense.split;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The single entry point for splitting an expense.
 * It checks the rules every split type shares, then hands the work to the right strategy.
 */
public class SplitCalculator {

    private final Map<SplitType, SplitStrategy> strategies = new EnumMap<>(SplitType.class);

    public SplitCalculator() {
        strategies.put(SplitType.EQUAL, new EqualSplitStrategy());
        strategies.put(SplitType.PERCENTAGE, new PercentageSplitStrategy());
        strategies.put(SplitType.EXACT, new ExactSplitStrategy());
    }

    public Map<Long, BigDecimal> calculate(SplitType type, BigDecimal total, List<SplitInput> inputs) {
        validateCommonRules(type, total, inputs);
        return strategies.get(type).split(total.setScale(2), inputs);
    }

    private void validateCommonRules(SplitType type, BigDecimal total, List<SplitInput> inputs) {
        if (type == null) {
            throw new InvalidSplitException("Split type is required");
        }
        if (total == null || total.signum() <= 0) {
            throw new InvalidSplitException("Total must be greater than 0");
        }
        if (total.scale() > 2) {
            throw new InvalidSplitException("Total can have at most 2 decimal places: " + total);
        }
        if (inputs == null || inputs.isEmpty()) {
            throw new InvalidSplitException("At least one participant is required");
        }
        Set<Long> seen = new HashSet<>();
        for (SplitInput input : inputs) {
            if (input.userId() == null) {
                throw new InvalidSplitException("Every participant needs a userId");
            }
            if (!seen.add(input.userId())) {
                throw new InvalidSplitException("User " + input.userId() + " appears more than once");
            }
        }
    }
}
