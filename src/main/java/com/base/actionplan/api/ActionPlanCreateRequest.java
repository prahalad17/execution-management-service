package com.base.actionplan.api;

import com.base.actionplan.domain.ActionPlanIntentionType;
import jakarta.validation.constraints.*;
import java.time.Instant;

public record ActionPlanCreateRequest(@NotBlank @Size(max = 10000) String description,
                                      @NotNull ActionPlanIntentionType intentionType,
                                      @NotNull Instant executionStartAt,
                                      Instant executionEndAt,
                                      @Size(max = 10000) String remarks) {
    @AssertTrue(message = "executionEndAt must not precede executionStartAt")
    public boolean isWindowValid() { return executionStartAt == null || executionEndAt == null || !executionEndAt.isBefore(executionStartAt); }
}
