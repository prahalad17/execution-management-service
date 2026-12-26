package com.base.service;

import com.base.dto.request.ActionEntryCreateRequest;
import com.base.dto.request.ActionEntryRequest;
import com.base.dto.response.ActionEntryResponse;
import com.base.dto.response.PageResponse;
import com.base.entity.ActionEntryActionType;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ActionEntryService {
    ActionEntryResponse create(ActionEntryCreateRequest request);

    ActionEntryResponse get(UUID id);

    PageResponse<ActionEntryResponse> list(ActionEntryActionType type, String query, Pageable pageable);

    ActionEntryResponse update(UUID id, ActionEntryRequest request);

    void delete(UUID id);
}
