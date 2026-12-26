package com.base.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ActionManagementApiTest {
    @Autowired MockMvc mvc;

    @Test void createsListsAndTransitionsOwnedPlan() throws Exception {
        String owner=UUID.randomUUID().toString();
        String body="{\"description\":\"Study Java\",\"intentionType\":\"DO\",\"executionStartAt\":\"2026-01-01T10:00:00Z\"}";
        String created=mvc.perform(post("/api/v1/action-plans").with(user(owner)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.actionPlanStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.userId").doesNotExist()).andReturn().getResponse().getContentAsString();
        String id=field(created,"id"); long version=Long.parseLong(field(created,"version"));
        mvc.perform(get("/api/v1/action-plans").with(user(owner)).param("actionPlanStatus","ACTIVE").param("page","0").param("size","10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(patch("/api/v1/action-plans/{id}/actionPlanStatus",id).with(user(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actionPlanStatus\":\"COMPLETED\",\"version\":"+version+"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.actionPlanStatus").value("COMPLETED"));
    }

    @Test void recordsEntriesIndependentlyAndAgainstOwnedPlans() throws Exception {
        String owner=UUID.randomUUID().toString();
        String plan=mvc.perform(post("/api/v1/action-plans").with(user(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Run\",\"intentionType\":\"DO\",\"executionStartAt\":\"2026-01-01T10:00:00Z\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id=field(plan,"id");
        mvc.perform(post("/api/v1/action-entries").with(user(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Unexpected walk\",\"actionType\":\"DID\",\"occurredAt\":\"2026-01-01T11:00:00Z\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.actionPlanId").doesNotExist());
        mvc.perform(post("/api/v1/action-entries").with(user(owner)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Ran\",\"actionType\":\"DID\",\"occurredAt\":\"2026-01-01T11:00:00Z\",\"actionPlanId\":\""+id+"\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.actionPlanId").value(id));
    }

    @Test void hidesForeignOwnedPlansAndRejectsInvalidInput() throws Exception {
        String id=mvc.perform(post("/api/v1/action-plans").with(user(UUID.randomUUID().toString())).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Private\",\"intentionType\":\"AVOID\",\"executionStartAt\":\"2026-01-01T10:00:00Z\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String planId=field(id,"id");
        mvc.perform(get("/api/v1/action-plans/{id}",planId).with(user(UUID.randomUUID().toString())))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(post("/api/v1/action-entries").with(user(UUID.randomUUID().toString())).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Bad\",\"actionType\":\"DID\",\"occurredAt\":\"2026-01-01T11:00:00Z\",\"actionPlanId\":\""+planId+"\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/action-plans").with(user(UUID.randomUUID().toString())).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    private String field(String json,String name) {
        java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("\\\""+name+"\\\":\\\"?([^,\\\"}]+)").matcher(json);
        if(!matcher.find()) throw new AssertionError("Missing response field: "+name);
        return matcher.group(1);
    }
}
