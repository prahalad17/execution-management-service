package com.base.dto.request;

import com.base.entity.ActionPlanStatus;
import jakarta.validation.constraints.*;

public record StatusChangeRequest(@NotNull ActionPlanStatus status, @NotNull @PositiveOrZero Long version) {
}
