package com.splitledger.settlement;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    @Query("""
            select s from Settlement s
              join fetch s.fromUser
              join fetch s.toUser
            where s.group.id = :groupId and s.deletedAt is null
            order by s.createdAt desc, s.id desc
            """)
    List<Settlement> findActiveByGroupId(@Param("groupId") Long groupId);

    Optional<Settlement> findByIdAndGroupIdAndDeletedAtIsNull(Long id, Long groupId);
}
