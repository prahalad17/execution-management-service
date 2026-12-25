package com.base.actionplan.domain;

import com.base.entity.BaseEntity;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "action_plan", uniqueConstraints = @UniqueConstraint(name = "uk_action_plan_user_id", columnNames = {"user_id", "id"}), indexes = {
        @Index(name = "idx_action_plan_user_id", columnList = "user_id"),
        @Index(name = "idx_action_plan_user_status", columnList = "user_id,status")
})
public class ActionPlan extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(name = "intention_type", nullable = false, length = 20)
    private ActionPlanIntentionType intentionType;
    @Column(name = "execution_start_at", nullable = false)
    private Instant executionStartAt;
    @Column(name = "execution_end_at")
    private Instant executionEndAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActionPlanStatus status;
    @Column(columnDefinition = "TEXT")
    private String remarks;

    protected ActionPlan() {
    }

    public ActionPlan(UUID userId, String description, ActionPlanIntentionType intentionType,
                      Instant executionStartAt, Instant executionEndAt, String remarks) {
        this.userId = require(userId, "userId");
        this.status = ActionPlanStatus.ACTIVE;
        changeDetails(description, intentionType, executionStartAt, executionEndAt, remarks);
    }

    public void changeDetails(String description, ActionPlanIntentionType intentionType,
                              Instant start, Instant end, String remarks) {
        if (description == null || description.isBlank()) throw new IllegalArgumentException("description is required");
        if (intentionType == null) throw new IllegalArgumentException("intentionType is required");
        if (start == null) throw new IllegalArgumentException("executionStartAt is required");
        if (end != null && end.isBefore(start))
            throw new IllegalArgumentException("executionEndAt must not precede executionStartAt");
        this.description = description.trim();
        this.intentionType = intentionType;
        this.executionStartAt = start;
        this.executionEndAt = end;
        this.remarks = remarks;
    }

    public void transitionTo(ActionPlanStatus target) {
        if (target == null || status != ActionPlanStatus.ACTIVE || target == ActionPlanStatus.ACTIVE)
            throw new IllegalStateException("Only active plans can transition to a terminal status");
        this.status = target;
    }

    private static UUID require(UUID value, String field) {
        if (value == null) throw new IllegalArgumentException(field + " is required");
        return value;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getDescription() {
        return description;
    }

    public ActionPlanIntentionType getIntentionType() {
        return intentionType;
    }

    public Instant getExecutionStartAt() {
        return executionStartAt;
    }

    public Instant getExecutionEndAt() {
        return executionEndAt;
    }

    public ActionPlanStatus getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }
}
