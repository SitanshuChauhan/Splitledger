package com.splitledger.expense;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // One query loads the expenses, who paid, every share, and each share's user.
    // (Hibernate removes the duplicate expense rows the share join creates.)
    // "deletedAt is null" hides soft-deleted expenses.
    @Query("""
            select e from Expense e
              join fetch e.paidBy
              left join fetch e.shares s
              left join fetch s.user
            where e.group.id = :groupId and e.deletedAt is null
            order by e.createdAt desc, e.id desc
            """)
    List<Expense> findActiveByGroupId(@Param("groupId") Long groupId);

    Optional<Expense> findByIdAndGroupIdAndDeletedAtIsNull(Long id, Long groupId);
}
