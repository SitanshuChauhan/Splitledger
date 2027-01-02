package com.splitledger.group;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseGroupRepository extends JpaRepository<ExpenseGroup, Long> {

    Optional<ExpenseGroup> findByInviteCode(String inviteCode);
}
