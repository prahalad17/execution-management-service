package com.base.entity;

import com.base.enums.ActionEntryActionType;
import com.base.enums.ActionPlanIntentionType;
import com.base.enums.ActionPlanStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class ActionPlanDomainTest {
    private final UUID user = UUID.randomUUID();

    @Test
    void startsActiveAndAllowsOnlyOneTerminalTransition() {
        ActionPlan p = new ActionPlan(user, "Study Java", ActionPlanIntentionType.DO, Instant.parse("2026-01-01T00:00:00Z"), null, null);
        assertThat(p.getActionPlanStatus()).isEqualTo(ActionPlanStatus.ACTIVE);
        p.transitionTo(ActionPlanStatus.COMPLETED);
        assertThat(p.getActionPlanStatus()).isEqualTo(ActionPlanStatus.COMPLETED);
        assertThatIllegalStateException().isThrownBy(() -> p.transitionTo(ActionPlanStatus.CANCELLED));
    }

    @Test
    void rejectsInvalidWindowAndPreservesEntryIndependence() {
        Instant start = Instant.parse("2026-01-02T00:00:00Z");
        assertThatIllegalArgumentException().isThrownBy(() -> new ActionPlan(user, "Plan", ActionPlanIntentionType.AVOID, start, start.minusSeconds(1), null));
        ActionEntry entry = new ActionEntry(user, null, "Walked", ActionEntryActionType.DID, start, null);
        assertThat(entry.getActionPlan()).isNull();
    }

    @Test
    void rejectsCrossUserPlanReference() {
        Instant at = Instant.parse("2026-01-02T00:00:00Z");
        ActionPlan plan = new ActionPlan(UUID.randomUUID(), "Plan", ActionPlanIntentionType.DO, at, null, null);
        assertThatIllegalArgumentException().isThrownBy(() -> new ActionEntry(user, plan, "Did it", ActionEntryActionType.DID, at, null));
    }
}
