package com.base.actionplan.api;

import com.base.actionplan.domain.ActionEntryActionType;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public record ActionEntryRequest(@NotBlank @Size(max = 10000) String description,
                                 @NotNull ActionEntryActionType actionType,
                                 @NotNull Instant occurredAt,
                                 UUID actionPlanId,
                                 @Size(max = 10000) String remarks,
                                 @NotNull @PositiveOrZero Long version) {}
