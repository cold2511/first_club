package com.firstclub.membership.domain.repository;

import com.firstclub.membership.domain.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    long countByUserId(Long userId);

    @Query("""
            SELECT COALESCE(SUM(o.amount), 0)
            FROM OrderEntity o
            WHERE o.user.id = :userId
              AND o.placedAt >= :monthStart
              AND o.placedAt < :monthEnd
            """)
    BigDecimal sumAmountForUserInPeriod(
            @Param("userId") Long userId,
            @Param("monthStart") Instant monthStart,
            @Param("monthEnd") Instant monthEnd);

    boolean existsByOrderReference(String orderReference);
}
