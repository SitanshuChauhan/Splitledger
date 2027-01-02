package com.splitledger.expense;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.splitledger.common.exception.BadRequestException;
import com.splitledger.expense.split.SplitCalculator;
import com.splitledger.expense.split.SplitInput;
import com.splitledger.group.ExpenseGroup;
import com.splitledger.group.GroupMemberRepository;
import com.splitledger.group.GroupService;
import com.splitledger.user.User;

@Service
public class ExpenseService {

    private final ExpenseRepository expenses;
    private final GroupMemberRepository members;
    private final GroupService groupService;
    private final SplitCalculator splitCalculator;
    private final Clock clock;

    public ExpenseService(ExpenseRepository expenses, GroupMemberRepository members, GroupService groupService,
                          SplitCalculator splitCalculator, Clock clock) {
        this.expenses = expenses;
        this.members = members;
        this.groupService = groupService;
        this.splitCalculator = splitCalculator;
        this.clock = clock;
    }

    /**
     * Data flow: request JSON -> checks (member? payer and participants in the group?)
     * -> SplitCalculator (Block 1) works out each share -> save expense + shares in ONE transaction -> response JSON.
     */
    @Transactional
    public ExpenseResponse create(Long groupId, Long userId, CreateExpenseRequest request) {
        ExpenseGroup group = groupService.requireMember(groupId, userId);

        Map<Long, User> memberById = members.findMembersOfGroup(groupId).stream()
                .map(member -> member.getUser())
                .collect(Collectors.toMap(User::getId, Function.identity()));

        User payer = memberById.get(request.paidByUserId());
        if (payer == null) {
            throw new BadRequestException("The person who paid must be a member of the group");
        }
        for (ShareRequest share : request.shares()) {
            if (!memberById.containsKey(share.userId())) {
                throw new BadRequestException("User " + share.userId() + " is not a member of this group");
            }
        }

        List<SplitInput> inputs = request.shares().stream()
                .map(share -> new SplitInput(share.userId(), share.value()))
                .toList();
        Map<Long, BigDecimal> amounts = splitCalculator.calculate(request.splitType(), request.amount(), inputs);

        Expense expense = new Expense(group, payer, memberById.get(userId), request.description().trim(),
                request.amount().setScale(2), request.splitType(), Instant.now(clock));
        amounts.forEach((memberId, amount) -> expense.addShare(memberById.get(memberId), amount));

        return ExpenseResponse.from(expenses.save(expense));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(Long groupId, Long userId) {
        groupService.requireMember(groupId, userId);
        return expenses.findActiveByGroupId(groupId).stream().map(ExpenseResponse::from).toList();
    }
}
