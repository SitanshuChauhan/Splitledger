package com.splitledger.balance;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Turns net balances into a short list of payments that settles everyone.
 *
 * Greedy idea: repeatedly match the person who is owed the MOST with the person who owes the MOST,
 * and make the biggest payment possible between them. Each payment settles at least one of the two,
 * so a group of N people needs at most N - 1 payments.
 * (Finding the true minimum is an NP-hard problem; this greedy answer is what real apps use.)
 */
public class DebtSimplifier {

    /** A person with an amount still to settle. Used inside the priority queues. */
    private record Party(Long userId, BigDecimal amount) {
    }

    // Biggest amount first; ties broken by user id so results are always the same (easy to test).
    private static final Comparator<Party> BIGGEST_FIRST =
            Comparator.comparing(Party::amount).reversed().thenComparing(Party::userId);

    public List<Payment> simplify(Map<Long, BigDecimal> balances) {
        BigDecimal total = balances.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.signum() != 0) {
            throw new IllegalArgumentException("Balances must add up to 0, but they add up to " + total);
        }

        PriorityQueue<Party> creditors = new PriorityQueue<>(BIGGEST_FIRST); // owed money
        PriorityQueue<Party> debtors = new PriorityQueue<>(BIGGEST_FIRST);   // owe money (stored as positive)
        balances.forEach((userId, balance) -> {
            if (balance.signum() > 0) {
                creditors.add(new Party(userId, balance));
            } else if (balance.signum() < 0) {
                debtors.add(new Party(userId, balance.negate()));
            }
        });

        List<Payment> payments = new ArrayList<>();
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Party creditor = creditors.poll();
            Party debtor = debtors.poll();
            BigDecimal amount = creditor.amount().min(debtor.amount());

            payments.add(new Payment(debtor.userId(), creditor.userId(), amount.setScale(2)));

            // Whoever is not fully settled goes back into the queue with what is left.
            BigDecimal creditorLeft = creditor.amount().subtract(amount);
            BigDecimal debtorLeft = debtor.amount().subtract(amount);
            if (creditorLeft.signum() > 0) {
                creditors.add(new Party(creditor.userId(), creditorLeft));
            }
            if (debtorLeft.signum() > 0) {
                debtors.add(new Party(debtor.userId(), debtorLeft));
            }
        }
        return payments;
    }
}
