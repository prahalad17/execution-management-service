package com.base.dto.request;

import com.base.enums.ActionPlanIntentionType;
import jakarta.validation.constraints.*;
import java.time.Instant;

public record ActionPlanRequest(@NotBlank @Size(max = 10000) String description,
                                @NotNull ActionPlanIntentionType intentionType,
                                @NotNull Instant executionStartAt,
                                Instant executionEndAt,
                                @Size(max = 10000) String remarks,
                                @NotNull @PositiveOrZero Long version) {
    @AssertTrue(message = "executionEndAt must not precede executionStartAt")
    public boolean isWindowValid() { return executionStartAt == null || executionEndAt == null || !executionEndAt.isBefore(executionStartAt); }
}
