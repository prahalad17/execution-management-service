package com.base.actionplan.api;

import com.base.actionplan.domain.*;
import java.time.Instant;
import java.util.UUID;

public record ActionEntryResponse(UUID id, UUID actionPlanId, String description, ActionEntryActionType actionType,
        Instant occurredAt, String remarks, Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
    public static ActionEntryResponse from(ActionEntry e) { return new ActionEntryResponse(e.getId(), e.getActionPlan() == null ? null : e.getActionPlan().getId(), e.getDescription(), e.getActionType(), e.getOccurredAt(), e.getRemarks(), e.getCreatedAt(), e.getUpdatedAt(), e.getCreatedBy(), e.getUpdatedBy(), e.getVersion()); }
}
