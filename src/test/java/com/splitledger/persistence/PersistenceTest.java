package com.splitledger.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.splitledger.expense.Expense;
import com.splitledger.expense.ExpenseRepository;
import com.splitledger.expense.split.SplitType;
import com.splitledger.group.ExpenseGroup;
import com.splitledger.group.ExpenseGroupRepository;
import com.splitledger.group.GroupMember;
import com.splitledger.group.GroupMemberRepository;
import com.splitledger.user.User;
import com.splitledger.user.UserRepository;

/**
 * Saves real rows into the in-memory database and reads them back.
 * @Transactional on a test = everything is rolled back afterwards, so tests don't affect each other.
 */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class PersistenceTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:00Z");

    @Autowired
    private UserRepository users;
    @Autowired
    private ExpenseGroupRepository groups;
    @Autowired
    private GroupMemberRepository members;
    @Autowired
    private ExpenseRepository expenses;

    @Test
    void savesAGroupWithMembersAndAnExpense() {
        User asha = users.save(new User("Asha", "asha@example.com", NOW));
        User ravi = users.save(new User("Ravi", "ravi@example.com", NOW));
        ExpenseGroup trip = groups.save(new ExpenseGroup("Goa trip", "GOA12345", asha, NOW));
        members.save(new GroupMember(trip, asha, NOW));
        members.save(new GroupMember(trip, ravi, NOW));

        Expense dinner = new Expense(trip, asha, asha, "Dinner", new BigDecimal("600.00"), SplitType.EQUAL, NOW);
        dinner.addShare(asha, new BigDecimal("300.00"));
        dinner.addShare(ravi, new BigDecimal("300.00"));
        expenses.save(dinner);   // cascade saves both shares too

        List<Expense> found = expenses.findActiveByGroupId(trip.getId());

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getShares()).hasSize(2);
        assertThat(found.get(0).getPaidBy().getName()).isEqualTo("Asha");
        assertThat(members.existsByGroupIdAndUserId(trip.getId(), ravi.getId())).isTrue();
        assertThat(members.findMembersOfGroup(trip.getId())).hasSize(2);
        assertThat(members.findGroupsOfUser(ravi.getId())).extracting(ExpenseGroup::getName).containsExactly("Goa trip");
        assertThat(groups.findByInviteCode("GOA12345")).isPresent();
        assertThat(users.findByEmail("ravi@example.com")).isPresent();
    }
}
