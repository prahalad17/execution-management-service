package com.base.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "action_entry", indexes = {
        @Index(name = "idx_action_entry_user_id", columnList = "user_id"),
        @Index(name = "idx_action_entry_user_occurred", columnList = "user_id,occurred_at"),
        @Index(name = "idx_action_entry_action_plan_id", columnList = "action_plan_id")
})
public class ActionEntry extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_plan_id", referencedColumnName = "id")
    private ActionPlan actionPlan;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 20)
    private ActionEntryActionType actionType;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
    @Column(columnDefinition = "TEXT")
    private String remarks;

    protected ActionEntry() {
    }

    public ActionEntry(UUID userId, ActionPlan actionPlan, String description, ActionEntryActionType actionType,
                       Instant occurredAt, String remarks) {
        if (userId == null) throw new IllegalArgumentException("userId is required");
        this.userId = userId;
        setDetails(actionPlan, description, actionType, occurredAt, remarks);
    }

    public void setDetails(ActionPlan plan, String description, ActionEntryActionType type, Instant occurredAt, String remarks) {
        if (description == null || description.isBlank()) throw new IllegalArgumentException("description is required");
        if (type == null) throw new IllegalArgumentException("actionType is required");
        if (occurredAt == null) throw new IllegalArgumentException("occurredAt is required");
        if (plan != null && !userId.equals(plan.getUserId()))
            throw new IllegalArgumentException("Action Plan must belong to the same user");
        this.actionPlan = plan;
        this.description = description.trim();
        this.actionType = type;
        this.occurredAt = occurredAt;
        this.remarks = remarks;
    }

    public UUID getUserId() {
        return userId;
    }

    public ActionPlan getActionPlan() {
        return actionPlan;
    }

    public String getDescription() {
        return description;
    }

    public ActionEntryActionType getActionType() {
        return actionType;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getRemarks() {
        return remarks;
    }
}
