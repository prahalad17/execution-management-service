package com.base.service.impl;

import com.base.dto.response.PageResponse;
import com.base.dto.request.ActionEntryCreateRequest;
import com.base.dto.request.ActionEntryRequest;
import com.base.dto.response.ActionEntryResponse;
import com.base.entity.ActionEntry;
import com.base.entity.ActionEntryActionType;
import com.base.entity.ActionPlan;
import com.base.exception.BadRequestException;
import com.base.exception.DataConflictException;
import com.base.exception.ResourceNotFoundException;
import com.base.repository.ActionEntryRepository;
import com.base.repository.ActionPlanRepository;
import com.base.security.CurrentUserProvider;
import com.base.service.ActionEntryService;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ActionEntryServiceImpl implements ActionEntryService {
    private final ActionEntryRepository entries;
    private final ActionPlanRepository plans;
    private final CurrentUserProvider users;

    public ActionEntryServiceImpl(ActionEntryRepository entries, ActionPlanRepository plans, CurrentUserProvider users) {
        this.entries = entries;
        this.plans = plans;
        this.users = users;
    }

    @Override
    @Transactional
    public ActionEntryResponse create(ActionEntryCreateRequest r) {
        UUID user = userId();
        ActionPlan plan = resolvePlan(r.actionPlanId(), user);
        return ActionEntryResponse.from(entries.save(new ActionEntry(user, plan, r.description(), r.actionType(), r.occurredAt(), r.remarks())));
    }

    @Override
    @Transactional(readOnly = true)
    public ActionEntryResponse get(UUID id) {
        return ActionEntryResponse.from(owned(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ActionEntryResponse> list(ActionEntryActionType type, String q, Pageable pageable) {
        UUID user = userId();
        String search = q == null ? null : q.trim();
        Page<ActionEntry> page;
        if (type != null && search != null && !search.isEmpty())
            page = entries.findByUserIdAndActionTypeAndDescriptionContainingIgnoreCase(user, type, search, pageable);
        else if (type != null) page = entries.findByUserIdAndActionType(user, type, pageable);
        else if (search != null && !search.isEmpty())
            page = entries.findByUserIdAndDescriptionContainingIgnoreCase(user, search, pageable);
        else page = entries.findByUserId(user, pageable);
        return new PageResponse<>(page.map(ActionEntryResponse::from));
    }

    @Override
    @Transactional
    public ActionEntryResponse update(UUID id, ActionEntryRequest r) {
        ActionEntry e = owned(id);
        checkVersion(e.getVersion(), r.version());
        e.setDetails(resolvePlan(r.actionPlanId(), e.getUserId()), r.description(), r.actionType(), r.occurredAt(), r.remarks());
        return ActionEntryResponse.from(entries.saveAndFlush(e));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        entries.delete(owned(id));
        entries.flush();
    }

    private ActionEntry owned(UUID id) {
        return entries.findByIdAndUserId(id, userId()).orElseThrow(() -> new ResourceNotFoundException("Action Entry not found"));
    }

    private ActionPlan resolvePlan(UUID id, UUID user) {
        if (id == null) return null;
        return plans.findByIdAndUserId(id, user).orElseThrow(() -> new ResourceNotFoundException("Action Plan not found"));
    }

    private UUID userId() {
        try {
            return UUID.fromString(users.requireUserId());
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new BadRequestException("Authenticated user identity must be a UUID");
        }
    }

    private void checkVersion(Long actual, Long supplied) {
        if (!actual.equals(supplied))
            throw new DataConflictException("Resource has changed; reload it before updating");
    }
}
