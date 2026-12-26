package com.base.dto.response;

import com.base.entity.ActionPlanIntentionType;
import com.base.entity.ActionPlanStatus;
import com.base.entity.ActionPlan;

import java.time.Instant;
import java.util.UUID;

public record ActionPlanResponse(UUID id, String description, ActionPlanIntentionType intentionType,
                                 Instant executionStartAt, Instant executionEndAt, ActionPlanStatus status, String remarks,
                                 Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
    public static ActionPlanResponse from (ActionPlan p){
        return new ActionPlanResponse(p.getId(), p.getDescription(), p.getIntentionType(), p.getExecutionStartAt(), p.getExecutionEndAt(), p.getStatus(), p.getRemarks(), p.getCreatedAt(), p.getUpdatedAt(), p.getCreatedBy(), p.getUpdatedBy(), p.getVersion());
    }
}
