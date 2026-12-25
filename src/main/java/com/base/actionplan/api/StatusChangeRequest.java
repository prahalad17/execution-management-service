package com.base.actionplan.api;

import com.base.actionplan.domain.ActionPlanStatus;
import jakarta.validation.constraints.*;

public record StatusChangeRequest(@NotNull ActionPlanStatus status, @NotNull @PositiveOrZero Long version) {}
