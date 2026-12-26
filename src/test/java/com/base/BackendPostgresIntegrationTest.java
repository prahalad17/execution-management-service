package com.base;

import com.base.entity.ActionEntry;
import com.base.entity.ActionEntryActionType;
import com.base.entity.ActionPlan;
import com.base.entity.ActionPlanIntentionType;
import com.base.repository.ActionEntryRepository;
import com.base.repository.ActionPlanRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class BackendPostgresIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");
    @Autowired
    JdbcTemplate jdbcTemplate;
    @Autowired
    ActionPlanRepository plans;
    @Autowired
    ActionEntryRepository entries;
    @Autowired
    EntityManager entityManager;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Test
    void startsAgainstPostgresAndFlywayIsAvailable() {
        assertThat(jdbcTemplate.queryForObject("select version()", String.class)).contains("PostgreSQL");
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from information_schema.tables where table_name = 'flyway_schema_history'", Integer.class))
                .isEqualTo(1);
    }

    @Test
    @Transactional
    void persistsOwnedEntitiesAuditsAndKeepsEntriesWhenPlanIsDeleted() {
        UUID owner = UUID.randomUUID();
        Instant now = Instant.parse("2026-03-01T12:00:00Z");
        ActionPlan plan = plans.saveAndFlush(new ActionPlan(owner, "Run", ActionPlanIntentionType.DO, now, null, null));
        ActionEntry linked = entries.saveAndFlush(new ActionEntry(owner, plan, "Ran", ActionEntryActionType.DID, now, null));
        ActionEntry independent = entries.saveAndFlush(new ActionEntry(owner, null, "Unexpected walk", ActionEntryActionType.DID, now, null));
        assertThat(plan.getCreatedAt()).isNotNull();
        assertThat(plan.getCreatedBy()).isEqualTo("system");
        assertThat(plans.findByIdAndUserId(plan.getId(), UUID.randomUUID())).isEmpty();
        assertThat(entries.findByIdAndUserId(independent.getId(), UUID.randomUUID())).isEmpty();
        assertThat(linked.getActionPlan().getId()).isEqualTo(plan.getId());
        plans.delete(plan);
        plans.flush();
        entityManager.clear();
        assertThat(entries.findByIdAndUserId(linked.getId(), owner).orElseThrow().getActionPlan()).isNull();
    }
}
