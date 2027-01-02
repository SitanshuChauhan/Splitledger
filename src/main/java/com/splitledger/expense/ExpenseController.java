package com.splitledger.expense;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/** Expenses live inside a group, so the URL says which group: /api/groups/{groupId}/expenses */
@RestController
@RequestMapping("/api/groups/{groupId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@RequestHeader("X-User-Id") Long userId,
                                  @PathVariable("groupId") Long groupId,
                                  @Valid @RequestBody CreateExpenseRequest request) {
        return expenseService.create(groupId, userId, request);
    }

    @GetMapping
    public List<ExpenseResponse> list(@RequestHeader("X-User-Id") Long userId,
                                      @PathVariable("groupId") Long groupId) {
        return expenseService.list(groupId, userId);
    }
}
