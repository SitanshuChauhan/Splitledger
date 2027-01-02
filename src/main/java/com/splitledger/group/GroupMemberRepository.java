package com.splitledger.group;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    // Derived query: "group.id = ? AND user.id = ?"
    boolean existsByGroupIdAndUserId(Long groupId, Long userId);

    // JPQL is SQL written against entity classes/fields instead of tables/columns.
    // "join fetch" loads each member's User in the same query (avoids one extra query per member).
    @Query("select m from GroupMember m join fetch m.user where m.group.id = :groupId order by m.id")
    List<GroupMember> findMembersOfGroup(@Param("groupId") Long groupId);

    @Query("select m.group from GroupMember m where m.user.id = :userId order by m.group.id")
    List<ExpenseGroup> findGroupsOfUser(@Param("userId") Long userId);
}
