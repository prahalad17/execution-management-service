package com.base.actionplan.application;

import com.base.actionplan.api.*;
import com.base.actionplan.domain.*;
import com.base.actionplan.persistence.ActionPlanRepository;
import com.base.common.dto.response.PageResponse;
import com.base.exception.*;
import com.base.security.CurrentUserProvider;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class ActionPlanService {
    private final ActionPlanRepository repository; private final CurrentUserProvider users;
    public ActionPlanService(ActionPlanRepository repository, CurrentUserProvider users) { this.repository = repository; this.users = users; }
    @Transactional public ActionPlanResponse create(ActionPlanCreateRequest r) { ActionPlan p = new ActionPlan(userId(), r.description(), r.intentionType(), r.executionStartAt(), r.executionEndAt(), r.remarks()); return ActionPlanResponse.from(repository.save(p)); }
    @Transactional(readOnly = true) public ActionPlanResponse get(UUID id) { return ActionPlanResponse.from(owned(id)); }
    @Transactional(readOnly = true) public PageResponse<ActionPlanResponse> list(ActionPlanStatus status, ActionPlanIntentionType type, String q, Pageable pageable) {
        UUID user = userId(); String search = q == null ? null : q.trim();
        Page<ActionPlan> page;
        if (status != null && type != null && search != null && !search.isEmpty()) page = repository.findByUserIdAndStatusAndIntentionTypeAndDescriptionContainingIgnoreCase(user,status,type,search,pageable);
        else if (status != null && search != null && !search.isEmpty()) page = repository.findByUserIdAndStatusAndDescriptionContainingIgnoreCase(user,status,search,pageable);
        else if (type != null && search != null && !search.isEmpty()) page = repository.findByUserIdAndIntentionTypeAndDescriptionContainingIgnoreCase(user,type,search,pageable);
        else if (status != null && type != null) page = repository.findByUserIdAndStatusAndIntentionType(user,status,type,pageable);
        else if (status != null) page = repository.findByUserIdAndStatus(user,status,pageable);
        else if (type != null) page = repository.findByUserIdAndIntentionType(user,type,pageable);
        else if (search != null && !search.isEmpty()) page = repository.findByUserIdAndDescriptionContainingIgnoreCase(user,search,pageable);
        else page = repository.findByUserId(user,pageable);
        return new PageResponse<>(page.map(ActionPlanResponse::from));
    }
    @Transactional public ActionPlanResponse update(UUID id, ActionPlanRequest r) { ActionPlan p = owned(id); checkVersion(p.getVersion(), r.version()); p.changeDetails(r.description(),r.intentionType(),r.executionStartAt(),r.executionEndAt(),r.remarks()); return ActionPlanResponse.from(repository.saveAndFlush(p)); }
    @Transactional public ActionPlanResponse changeStatus(UUID id, StatusChangeRequest r) { ActionPlan p = owned(id); checkVersion(p.getVersion(),r.version()); try { p.transitionTo(r.status()); return ActionPlanResponse.from(repository.saveAndFlush(p)); } catch (IllegalStateException e) { throw new BusinessException(e.getMessage()); } }
    @Transactional public void delete(UUID id) { repository.delete(owned(id)); repository.flush(); }
    private ActionPlan owned(UUID id) { return repository.findByIdAndUserId(id,userId()).orElseThrow(() -> new ResourceNotFoundException("Action Plan not found")); }
    private UUID userId() { try { return UUID.fromString(users.requireUserId()); } catch (IllegalStateException | IllegalArgumentException e) { throw new BadRequestException("Authenticated user identity must be a UUID"); } }
    private void checkVersion(Long actual, Long supplied) { if (!actual.equals(supplied)) throw new DataConflictException("Resource has changed; reload it before updating"); }
}
