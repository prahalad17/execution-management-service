package com.base.entity;

import com.base.enums.ActionEntryActionType;
import com.base.enums.ActionEntryStatus;
import com.base.enums.TrackingType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static com.base.util.DomainGuardsUtil.*;

@Entity
@Table(name = "action_entry", indexes = {
        @Index(name = "idx_action_entry_user_id", columnList = "user_id"),
        @Index(name = "idx_action_entry_user_logged", columnList = "user_id,logged_at"),
        @Index(name = "idx_action_entry_action_plan_id", columnList = "action_plan_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionEntry extends BaseEntity {

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_plan_id", referencedColumnName = "id")
    private ActionPlan actionPlan;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 20, updatable = false)
    private ActionEntryActionType actionType;

    @Column(name = "logged_at", nullable = false)
    private Instant loggedAt;

    @Column(name = "action_entry_date", nullable = false, updatable = false)
    private LocalDate actionEntryDate;

    @Column(name = "action_entry_name", length = 100, nullable = false)
    private String actionEntryName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionEntryStatus actionEntryStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrackingType actionEntryTrackingType;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    private ActionEntry(
            UUID userId,
            ActionPlan actionPlan,
            String description,
            ActionEntryActionType actionType,
            Instant loggedAt,
            LocalDate actionEntryDate,
            String actionEntryName,
            ActionEntryStatus actionEntryStatus,
            TrackingType actionEntryTrackingType,
            String remarks) {
        this.userId = requireNonNull(userId, "userId is required");
        this.actionPlan = actionPlan;
        this.description = normalize(requireNonEmpty(description, "description is required"));
        this.actionType = requireNonNull(actionType, "actionType is required");
        this.loggedAt = requireNonNull(loggedAt, "loggedAt is required");
        this.actionEntryDate = requireNonNull(actionEntryDate, "actionEntryDate is required");
        this.actionEntryName = normalize(requireNonEmpty(actionEntryName, "actionEntryName is required"));
        this.actionEntryStatus = requireNonNull(actionEntryStatus, "actionEntryStatus is required");
        this.actionEntryTrackingType = requireNonNull(actionEntryTrackingType, "actionEntryTrackingType is required");
        this.remarks = normalize(remarks);
    }

    public static ActionEntry create(
            UUID userId,
            ActionPlan actionPlan,
            String description,
            ActionEntryActionType actionType,
            Instant loggedAt,
            LocalDate actionEntryDate,
            String actionEntryName,
            ActionEntryStatus actionEntryStatus,
            TrackingType actionEntryTrackingType,
            String remarks) {
        return new ActionEntry(userId, actionPlan, description, actionType, loggedAt, actionEntryDate,
                actionEntryName, actionEntryStatus, actionEntryTrackingType, remarks);
    }

    public void updateDetails(
            String description,
            Instant loggedAt,
            String actionEntryName,
            TrackingType actionEntryTrackingType,
            String remarks) {
        this.description = normalize(requireNonEmpty(description, "description is required"));
        this.loggedAt = requireNonNull(loggedAt, "loggedAt is required");
        this.actionEntryName = normalize(requireNonEmpty(actionEntryName, "actionEntryName is required"));
        this.actionEntryTrackingType = requireNonNull(actionEntryTrackingType, "actionEntryTrackingType is required");
        this.remarks = normalize(remarks);
    }

    public void transitionTo(ActionEntryStatus target) {
        requireNonNull(target, "actionEntryStatus is required");
        boolean allowed = switch (actionEntryStatus) {
            case IN_PROGRESS -> target == ActionEntryStatus.PARTIALLY_COMPLETED
                    || target == ActionEntryStatus.COMPLETED
                    || target == ActionEntryStatus.AVOIDED;
            case PARTIALLY_COMPLETED -> target == ActionEntryStatus.IN_PROGRESS
                    || target == ActionEntryStatus.COMPLETED
                    || target == ActionEntryStatus.AVOIDED;
            case COMPLETED, AVOIDED -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Cannot transition Action Entry from " + actionEntryStatus + " to " + target);
        }
        this.actionEntryStatus = target;
    }

    public void updateRemarks(String remarks) {
        this.remarks = normalize(remarks);
    }
}
