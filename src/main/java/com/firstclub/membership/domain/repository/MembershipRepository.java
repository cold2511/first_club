package com.firstclub.membership.domain.repository;

import com.firstclub.membership.domain.entity.MembershipEntity;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<MembershipEntity, Long> {

    Optional<MembershipEntity> findFirstByUserIdAndStatusOrderByCreatedAtDesc(
            Long userId, SubscriptionStatus status);

    List<MembershipEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}
