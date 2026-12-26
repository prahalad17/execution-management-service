package com.base.repository;

import com.base.entity.ActionEntry;
import com.base.entity.ActionEntryActionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ActionEntryRepository extends JpaRepository<ActionEntry, UUID> {
    Optional<ActionEntry> findByIdAndUserId(UUID id, UUID userId);

    Page<ActionEntry> findByUserIdAndActionTypeAndDescriptionContainingIgnoreCase(UUID userId, ActionEntryActionType actionType, String description, Pageable pageable);

    Page<ActionEntry> findByUserIdAndActionType(UUID userId, ActionEntryActionType actionType, Pageable pageable);

    Page<ActionEntry> findByUserIdAndDescriptionContainingIgnoreCase(UUID userId, String description, Pageable pageable);

    Page<ActionEntry> findByUserId(UUID userId, Pageable pageable);
}
