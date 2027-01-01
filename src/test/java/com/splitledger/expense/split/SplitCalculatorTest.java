package com.splitledger.expense.split;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class SplitCalculatorTest {

    private final SplitCalculator calculator = new SplitCalculator();

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    // ---------- EQUAL ----------

    @Test
    void equalSplitDividesEvenly() {
        Map<Long, BigDecimal> shares = calculator.calculate(SplitType.EQUAL, money("300"),
                List.of(SplitInput.of(1L), SplitInput.of(2L), SplitInput.of(3L)));

        assertEquals(Map.of(1L, money("100.00"), 2L, money("100.00"), 3L, money("100.00")), shares);
    }

    @Test
    void equalSplitGivesLeftoverCentsToTheFirstPeople() {
        // 100.00 / 3 = 33.33 each = 99.99, so one cent is left over and goes to the first person
        Map<Long, BigDecimal> shares = calculator.calculate(SplitType.EQUAL, money("100.00"),
                List.of(SplitInput.of(1L), SplitInput.of(2L), SplitInput.of(3L)));

        assertEquals(Map.of(1L, money("33.34"), 2L, money("33.33"), 3L, money("33.33")), shares);
    }

    // ---------- PERCENTAGE ----------

    @Test
    void percentageSplitUsesEachPercentage() {
        Map<Long, BigDecimal> shares = calculator.calculate(SplitType.PERCENTAGE, money("1000.00"),
                List.of(SplitInput.of(1L, "50"), SplitInput.of(2L, "30"), SplitInput.of(3L, "20")));

        assertEquals(Map.of(1L, money("500.00"), 2L, money("300.00"), 3L, money("200.00")), shares);
    }

    @Test
    void percentageSplitStillAddsUpToTheTotalAfterRounding() {
        // 33.33% of 10.00 = 3.333 -> 3.33; three of those = 9.99, plus the leftover cent
        Map<Long, BigDecimal> shares = calculator.calculate(SplitType.PERCENTAGE, money("10.00"),
                List.of(SplitInput.of(1L, "33.34"), SplitInput.of(2L, "33.33"), SplitInput.of(3L, "33.33")));

        assertEquals(money("10.00"), shares.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void percentagesMustAddUpTo100() {
        assertThrows(InvalidSplitException.class, () -> calculator.calculate(SplitType.PERCENTAGE, money("100"),
                List.of(SplitInput.of(1L, "50"), SplitInput.of(2L, "40"))));
    }

    // ---------- EXACT ----------

    @Test
    void exactSplitKeepsTheGivenAmounts() {
        Map<Long, BigDecimal> shares = calculator.calculate(SplitType.EXACT, money("500.00"),
                List.of(SplitInput.of(1L, "120.50"), SplitInput.of(2L, "379.50")));

        assertEquals(Map.of(1L, money("120.50"), 2L, money("379.50")), shares);
    }

    @Test
    void exactAmountsMustAddUpToTheTotal() {
        assertThrows(InvalidSplitException.class, () -> calculator.calculate(SplitType.EXACT, money("500.00"),
                List.of(SplitInput.of(1L, "100"), SplitInput.of(2L, "100"))));
    }

    // ---------- COMMON RULES ----------

    @Test
    void totalMustBePositive() {
        assertThrows(InvalidSplitException.class,
                () -> calculator.calculate(SplitType.EQUAL, money("0"), List.of(SplitInput.of(1L))));
    }

    @Test
    void totalCannotHaveMoreThanTwoDecimals() {
        assertThrows(InvalidSplitException.class,
                () -> calculator.calculate(SplitType.EQUAL, money("10.005"), List.of(SplitInput.of(1L))));
    }

    @Test
    void sameUserCannotAppearTwice() {
        assertThrows(InvalidSplitException.class, () -> calculator.calculate(SplitType.EQUAL, money("10"),
                List.of(SplitInput.of(1L), SplitInput.of(1L))));
    }

    @Test
    void atLeastOneParticipantIsRequired() {
        assertThrows(InvalidSplitException.class,
                () -> calculator.calculate(SplitType.EQUAL, money("10"), List.of()));
    }
}
