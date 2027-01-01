package com.splitledger.balance;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Works out each person's NET balance in a group.
 *   positive balance = others owe this person money (creditor)
 *   negative balance = this person owes money (debtor)
 * The balances of a group always add up to exactly 0.
 *
 * Create a new calculator for each calculation: it remembers what you add to it.
 */
public class BalanceCalculator {

    private final Map<Long, BigDecimal> balances = new LinkedHashMap<>();

    /** Make sure a member shows up even if they have no expenses yet (balance 0). */
    public void addMember(Long userId) {
        balances.putIfAbsent(userId, BigDecimal.ZERO);
    }

    /**
     * payerId paid the whole bill; shares says how much of it each person consumed.
     * Every other participant now owes the payer their share.
     */
    public void addExpense(Long payerId, Map<Long, BigDecimal> shares) {
        addMember(payerId);
        shares.forEach((userId, share) -> {
            if (!userId.equals(payerId)) {
                change(payerId, share);           // payer is owed more
                change(userId, share.negate());   // participant owes more
            }
        });
    }

    /** fromUserId paid toUserId real money: the payer's debt goes down, the receiver is owed less. */
    public void addSettlement(Long fromUserId, Long toUserId, BigDecimal amount) {
        change(fromUserId, amount);
        change(toUserId, amount.negate());
    }

    public Map<Long, BigDecimal> balances() {
        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        balances.forEach((userId, balance) -> result.put(userId, balance.setScale(2)));
        return result;
    }

    private void change(Long userId, BigDecimal delta) {
        balances.merge(userId, delta, BigDecimal::add);
    }
}
