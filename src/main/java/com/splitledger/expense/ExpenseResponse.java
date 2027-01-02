package com.splitledger.expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.splitledger.expense.split.SplitType;

public record ExpenseResponse(
        Long id,
        String description,
        BigDecimal amount,
        SplitType splitType,
        Long paidByUserId,
        String paidByName,
        Instant createdAt,
        List<ShareResponse> shares) {

    public static ExpenseResponse from(Expense expense) {
        List<ShareResponse> shares = expense.getShares().stream()
                .map(share -> new ShareResponse(share.getUser().getId(), share.getUser().getName(), share.getAmount()))
                .toList();
        return new ExpenseResponse(expense.getId(), expense.getDescription(), expense.getAmount(),
                expense.getSplitType(), expense.getPaidBy().getId(), expense.getPaidBy().getName(),
                expense.getCreatedAt(), shares);
    }
}
