package com.splitledger.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;

class BalanceCalculatorTest {

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    @Test
    void payerIsOwedEveryoneElsesShare() {
        // A (1) pays 300 for dinner, split equally between A, B (2) and C (3)
        BalanceCalculator calculator = new BalanceCalculator();
        calculator.addExpense(1L, Map.of(1L, money("100.00"), 2L, money("100.00"), 3L, money("100.00")));

        Map<Long, BigDecimal> balances = calculator.balances();

        assertEquals(money("200.00"), balances.get(1L));
        assertEquals(money("-100.00"), balances.get(2L));
        assertEquals(money("-100.00"), balances.get(3L));
    }

    @Test
    void settlementReducesTheDebt() {
        BalanceCalculator calculator = new BalanceCalculator();
        calculator.addExpense(1L, Map.of(1L, money("100.00"), 2L, money("100.00")));
        calculator.addSettlement(2L, 1L, money("100.00")); // B pays A back

        Map<Long, BigDecimal> balances = calculator.balances();

        assertEquals(money("0.00"), balances.get(1L));
        assertEquals(money("0.00"), balances.get(2L));
    }

    @Test
    void memberWithNoExpensesHasZeroBalance() {
        BalanceCalculator calculator = new BalanceCalculator();
        calculator.addMember(9L);

        assertEquals(money("0.00"), calculator.balances().get(9L));
    }

    @Test
    void balancesAlwaysAddUpToZero() {
        BalanceCalculator calculator = new BalanceCalculator();
        calculator.addExpense(1L, Map.of(1L, money("33.34"), 2L, money("33.33"), 3L, money("33.33")));
        calculator.addExpense(2L, Map.of(1L, money("10.00"), 3L, money("40.00")));
        calculator.addSettlement(3L, 1L, money("5.00"));

        BigDecimal sum = calculator.balances().values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(0, sum.signum());
    }
}
