package com.base.repository;

import com.base.entity.ActionPlan;
import com.base.entity.ActionPlanIntentionType;
import com.base.entity.ActionPlanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ActionPlanRepository extends JpaRepository<ActionPlan, UUID> {
    Optional<ActionPlan> findByIdAndUserId(UUID id, UUID userId);

    Page<ActionPlan> findByUserIdAndStatusAndIntentionTypeAndDescriptionContainingIgnoreCase(UUID userId, ActionPlanStatus status, ActionPlanIntentionType intentionType, String description, Pageable pageable);

    Page<ActionPlan> findByUserIdAndStatusAndDescriptionContainingIgnoreCase(UUID userId, ActionPlanStatus status, String description, Pageable pageable);

    Page<ActionPlan> findByUserIdAndIntentionTypeAndDescriptionContainingIgnoreCase(UUID userId, ActionPlanIntentionType intentionType, String description, Pageable pageable);

    Page<ActionPlan> findByUserIdAndStatusAndIntentionType(UUID userId, ActionPlanStatus status, ActionPlanIntentionType intentionType, Pageable pageable);

    Page<ActionPlan> findByUserIdAndStatus(UUID userId, ActionPlanStatus status, Pageable pageable);

    Page<ActionPlan> findByUserIdAndIntentionType(UUID userId, ActionPlanIntentionType intentionType, Pageable pageable);

    Page<ActionPlan> findByUserIdAndDescriptionContainingIgnoreCase(UUID userId, String description, Pageable pageable);

    Page<ActionPlan> findByUserId(UUID userId, Pageable pageable);
}
