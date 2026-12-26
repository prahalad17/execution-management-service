package com.base.service.impl;

import com.base.dto.response.PageResponse;
import com.base.dto.request.ActionPlanCreateRequest;
import com.base.dto.request.ActionPlanRequest;
import com.base.dto.request.StatusChangeRequest;
import com.base.dto.response.ActionPlanResponse;
import com.base.entity.ActionPlan;
import com.base.entity.ActionPlanIntentionType;
import com.base.entity.ActionPlanStatus;
import com.base.exception.BadRequestException;
import com.base.exception.BusinessException;
import com.base.exception.DataConflictException;
import com.base.exception.ResourceNotFoundException;
import com.base.repository.ActionPlanRepository;
import com.base.security.CurrentUserProvider;
import com.base.service.ActionPlanService;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ActionPlanServiceImpl implements ActionPlanService {
    private final ActionPlanRepository repository;
    private final CurrentUserProvider users;

    public ActionPlanServiceImpl(ActionPlanRepository repository, CurrentUserProvider users) {
        this.repository = repository;
        this.users = users;
    }

    @Override
    @Transactional
    public ActionPlanResponse create(ActionPlanCreateRequest r) {
        ActionPlan p = new ActionPlan(userId(), r.description(), r.intentionType(), r.executionStartAt(), r.executionEndAt(), r.remarks());
        return ActionPlanResponse.from(repository.save(p));
    }

    @Override
    @Transactional(readOnly = true)
    public ActionPlanResponse get(UUID id) {
        return ActionPlanResponse.from(owned(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ActionPlanResponse> list(ActionPlanStatus status, ActionPlanIntentionType type, String q, Pageable pageable) {
        UUID user = userId();
        String search = q == null ? null : q.trim();
        Page<ActionPlan> page;
        if (status != null && type != null && search != null && !search.isEmpty())
            page = repository.findByUserIdAndStatusAndIntentionTypeAndDescriptionContainingIgnoreCase(user, status, type, search, pageable);
        else if (status != null && search != null && !search.isEmpty())
            page = repository.findByUserIdAndStatusAndDescriptionContainingIgnoreCase(user, status, search, pageable);
        else if (type != null && search != null && !search.isEmpty())
            page = repository.findByUserIdAndIntentionTypeAndDescriptionContainingIgnoreCase(user, type, search, pageable);
        else if (status != null && type != null)
            page = repository.findByUserIdAndStatusAndIntentionType(user, status, type, pageable);
        else if (status != null) page = repository.findByUserIdAndStatus(user, status, pageable);
        else if (type != null) page = repository.findByUserIdAndIntentionType(user, type, pageable);
        else if (search != null && !search.isEmpty())
            page = repository.findByUserIdAndDescriptionContainingIgnoreCase(user, search, pageable);
        else page = repository.findByUserId(user, pageable);
        return new PageResponse<>(page.map(ActionPlanResponse::from));
    }

    @Override
    @Transactional
    public ActionPlanResponse update(UUID id, ActionPlanRequest r) {
        ActionPlan p = owned(id);
        checkVersion(p.getVersion(), r.version());
        p.changeDetails(r.description(), r.intentionType(), r.executionStartAt(), r.executionEndAt(), r.remarks());
        return ActionPlanResponse.from(repository.saveAndFlush(p));
    }

    @Override
    @Transactional
    public ActionPlanResponse changeStatus(UUID id, StatusChangeRequest r) {
        ActionPlan p = owned(id);
        checkVersion(p.getVersion(), r.version());
        try {
            p.transitionTo(r.status());
            return ActionPlanResponse.from(repository.saveAndFlush(p));
        } catch (IllegalStateException e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        repository.delete(owned(id));
        repository.flush();
    }

    private ActionPlan owned(UUID id) {
        return repository.findByIdAndUserId(id, userId()).orElseThrow(() -> new ResourceNotFoundException("Action Plan not found"));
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
