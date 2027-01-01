package com.splitledger.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class DebtSimplifierTest {

    private final DebtSimplifier simplifier = new DebtSimplifier();

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    @Test
    void twoDebtorsPayOneCreditor() {
        List<Payment> payments = simplifier.simplify(Map.of(
                1L, money("200.00"), 2L, money("-100.00"), 3L, money("-100.00")));

        assertEquals(List.of(
                new Payment(2L, 1L, money("100.00")),
                new Payment(3L, 1L, money("100.00"))), payments);
    }

    @Test
    void circularDebtCancelsOut() {
        // A owes B 100, B owes C 100, C owes A 100 -> everyone's NET balance is 0 -> nobody pays anything
        BalanceCalculator calculator = new BalanceCalculator();
        calculator.addExpense(2L, Map.of(1L, money("100.00"))); // B paid for A
        calculator.addExpense(3L, Map.of(2L, money("100.00"))); // C paid for B
        calculator.addExpense(1L, Map.of(3L, money("100.00"))); // A paid for C

        List<Payment> payments = simplifier.simplify(calculator.balances());

        assertTrue(payments.isEmpty());
    }

    @Test
    void chainOfDebtsBecomesOnePayment() {
        // A owes B 50 and B owes C 50 -> simplest is A pays C 50 directly
        List<Payment> payments = simplifier.simplify(Map.of(
                1L, money("-50.00"), 2L, money("0.00"), 3L, money("50.00")));

        assertEquals(List.of(new Payment(1L, 3L, money("50.00"))), payments);
    }

    @Test
    void neverNeedsMoreThanNMinusOnePayments() {
        Map<Long, BigDecimal> balances = new LinkedHashMap<>();
        balances.put(1L, money("70.00"));
        balances.put(2L, money("30.00"));
        balances.put(3L, money("-45.00"));
        balances.put(4L, money("-40.00"));
        balances.put(5L, money("-15.00"));

        List<Payment> payments = simplifier.simplify(balances);

        assertTrue(payments.size() <= balances.size() - 1);
        // Apply every payment: the payer's balance goes up, the receiver's goes down. Everyone must end at 0.
        Map<Long, BigDecimal> after = new LinkedHashMap<>(balances);
        for (Payment p : payments) {
            after.merge(p.fromUserId(), p.amount(), BigDecimal::add);
            after.merge(p.toUserId(), p.amount().negate(), BigDecimal::add);
        }
        after.values().forEach(balance -> assertEquals(0, balance.signum()));
    }

    @Test
    void balancesThatDoNotAddUpToZeroAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> simplifier.simplify(Map.of(1L, money("10.00"), 2L, money("-5.00"))));
    }
}
