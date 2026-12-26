package com.base.entity;

import com.base.enums.ActionPlanIntentionType;
import com.base.enums.ActionPlanStatus;
import com.base.enums.PlanSource;
import com.base.enums.TrackingType;
import com.base.util.DomainGuardsUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "action_plan",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_action_plan_user_id",
                columnNames = {"user_id", "id"}
        ),
        indexes = {
                @Index(name = "idx_action_plan_user_id", columnList = "user_id"),
                @Index(name = "idx_action_plan_user_status", columnList = "user_id,action_plan_status")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionPlan extends BaseEntity {

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(nullable = false, length = 100)
    private String actionPlanName;

    @Column(name = "action_plan_date")
    private LocalDate actionPlanDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanSource actionPlanSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_plan_status", nullable = false, length = 30)
    private ActionPlanStatus actionPlanStatus;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "intention_type", nullable = false, length = 20)
    private ActionPlanIntentionType intentionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrackingType actionPlanTrackingType;

    @Column(name = "execution_start_at", nullable = false)
    private Instant executionStartAt;

    @Column(name = "execution_end_at")
    private Instant executionEndAt;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    private ActionPlan(
            UUID userId,
            String actionPlanName,
            LocalDate actionPlanDate,
            String description,
            ActionPlanIntentionType intentionType,
            TrackingType trackingType,
            PlanSource source,
            Instant executionStartAt,
            Instant executionEndAt,
            String remarks) {
        this.userId = DomainGuardsUtil.requireNonNull(userId, "userId is required");
        this.actionPlanName = requireText(actionPlanName, "actionPlanName");
        this.actionPlanDate = actionPlanDate;
        this.description = requireText(description, "description");
        this.intentionType = DomainGuardsUtil.requireNonNull(intentionType, "intentionType is required");
        this.actionPlanTrackingType = DomainGuardsUtil.requireNonNull(trackingType, "trackingType is required");
        this.actionPlanSource = DomainGuardsUtil.requireNonNull(source, "planSource is required");
        this.actionPlanStatus = ActionPlanStatus.SCHEDULED;
        validateExecutionWindow(executionStartAt, executionEndAt);
        this.executionStartAt = executionStartAt;
        this.executionEndAt = executionEndAt;
        this.remarks = normalizeRemarks(remarks);
    }

    public static ActionPlan createUserActionPlan(
            UUID userId,
            String actionPlanName,
            LocalDate actionPlanDate,
            String description,
            ActionPlanIntentionType intentionType,
            TrackingType trackingType,
            Instant executionStartAt,
            Instant executionEndAt,
            String remarks) {
        return new ActionPlan(userId, actionPlanName, actionPlanDate, description, intentionType, trackingType,
                PlanSource.USER_ENTRY, executionStartAt, executionEndAt, remarks);
    }

    public static ActionPlan createSystemActionPlan(
            UUID userId,
            String actionPlanName,
            LocalDate actionPlanDate,
            String description,
            ActionPlanIntentionType intentionType,
            TrackingType trackingType,
            Instant executionStartAt,
            Instant executionEndAt,
            String remarks) {
        return new ActionPlan(userId, actionPlanName, actionPlanDate, description, intentionType, trackingType,
                PlanSource.SYSTEM_BASELINE, executionStartAt, executionEndAt, remarks);
    }

    public void updateDetails(
            String actionPlanName,
            LocalDate actionPlanDate,
            String description,
            ActionPlanIntentionType intentionType,
            TrackingType trackingType,
            Instant executionStartAt,
            Instant executionEndAt,
            String remarks) {
        validateExecutionWindow(executionStartAt, executionEndAt);
        this.actionPlanName = requireText(actionPlanName, "actionPlanName");
        this.actionPlanDate = actionPlanDate;
        this.description = requireText(description, "description");
        this.intentionType = DomainGuardsUtil.requireNonNull(intentionType, "intentionType is required");
        this.actionPlanTrackingType = DomainGuardsUtil.requireNonNull(trackingType, "trackingType is required");
        this.executionStartAt = executionStartAt;
        this.executionEndAt = executionEndAt;
        this.remarks = normalizeRemarks(remarks);
    }

    public void transitionTo(ActionPlanStatus target) {
        DomainGuardsUtil.requireNonNull(target, "status is required");
        boolean allowed = switch (actionPlanStatus) {
            case SCHEDULED -> target == ActionPlanStatus.IN_PROGRESS
                    || target == ActionPlanStatus.CANCELLED
                    || target == ActionPlanStatus.MISSED;
            case IN_PROGRESS -> target == ActionPlanStatus.PARTIALLY_COMPLETED
                    || target == ActionPlanStatus.COMPLETED
                    || target == ActionPlanStatus.CANCELLED
                    || target == ActionPlanStatus.MISSED;
            case PARTIALLY_COMPLETED -> target == ActionPlanStatus.IN_PROGRESS
                    || target == ActionPlanStatus.COMPLETED
                    || target == ActionPlanStatus.CANCELLED;
            case COMPLETED, CANCELLED, MISSED -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Cannot transition Action Plan from " + actionPlanStatus + " to " + target);
        }
        this.actionPlanStatus = target;
    }

    private static void validateExecutionWindow(Instant start, Instant end) {
        DomainGuardsUtil.requireNonNull(start, "executionStartAt is required");
        if (end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("executionEndAt must not precede executionStartAt");
        }
    }

    private static String requireText(String value, String field) {
        return DomainGuardsUtil.normalize(DomainGuardsUtil.requireNonEmpty(value, field + " is required"));
    }

    private static String normalizeRemarks(String remarks) {
        return DomainGuardsUtil.normalize(remarks);
    }
}
