package com.base.dto.response;

import com.base.enums.ActionPlanIntentionType;
import com.base.enums.ActionPlanStatus;
import com.base.entity.ActionPlan;

import java.time.Instant;
import java.util.UUID;

public record ActionPlanResponse(UUID id, String description, ActionPlanIntentionType intentionType,
                                 Instant executionStartAt, Instant executionEndAt, ActionPlanStatus actionPlanStatus, String remarks,
                                 Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
    public static ActionPlanResponse from (ActionPlan p){
        return new ActionPlanResponse(p.getId(), p.getDescription(), p.getIntentionType(), p.getExecutionStartAt(), p.getExecutionEndAt(), p.getActionPlanStatus(), p.getRemarks(), p.getCreatedAt(), p.getUpdatedAt(), p.getCreatedBy(), p.getUpdatedBy(), p.getVersion());
    }
}
