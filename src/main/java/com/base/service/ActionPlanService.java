package com.base.service;

import com.base.dto.request.ActionPlanCreateRequest;
import com.base.dto.request.ActionPlanRequest;
import com.base.dto.request.StatusChangeRequest;
import com.base.dto.response.ActionPlanResponse;
import com.base.dto.response.PageResponse;
import com.base.entity.ActionPlanIntentionType;
import com.base.entity.ActionPlanStatus;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ActionPlanService {
    ActionPlanResponse create(ActionPlanCreateRequest request);

    ActionPlanResponse get(UUID id);

    PageResponse<ActionPlanResponse> list(ActionPlanStatus status, ActionPlanIntentionType type, String query, Pageable pageable);

    ActionPlanResponse update(UUID id, ActionPlanRequest request);

    ActionPlanResponse changeStatus(UUID id, StatusChangeRequest request);

    void delete(UUID id);
}
