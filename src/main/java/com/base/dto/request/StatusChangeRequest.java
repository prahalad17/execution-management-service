package com.base.dto.request;

import com.base.enums.ActionPlanStatus;
import jakarta.validation.constraints.*;

public record StatusChangeRequest(@NotNull ActionPlanStatus status, @NotNull @PositiveOrZero Long version) {
}
