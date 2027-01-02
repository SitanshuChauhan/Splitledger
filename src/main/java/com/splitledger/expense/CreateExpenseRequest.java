package com.splitledger.expense;

import java.math.BigDecimal;
import java.util.List;

import com.splitledger.expense.split.SplitType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Example JSON:
 * {"description":"Dinner","amount":900.00,"paidByUserId":1,"splitType":"EQUAL",
 *  "shares":[{"userId":1},{"userId":2},{"userId":3}]}
 */
public record CreateExpenseRequest(
        @NotBlank @Size(max = 200) String description,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotNull Long paidByUserId,
        @NotNull SplitType splitType,
        @NotEmpty List<@Valid @NotNull ShareRequest> shares) {
}
