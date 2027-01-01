package com.splitledger.expense.split;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Strategy pattern: one interface, one implementation per split type.
 * Returns userId -> amount that user owes for this expense (always 2 decimal places, sums to the total).
 */
public interface SplitStrategy {

    Map<Long, BigDecimal> split(BigDecimal total, List<SplitInput> inputs);
}
