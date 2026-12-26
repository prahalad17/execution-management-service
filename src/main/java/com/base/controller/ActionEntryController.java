package com.base.controller;

import com.base.dto.request.ActionEntryCreateRequest;
import com.base.dto.request.ActionEntryRequest;
import com.base.dto.response.ActionEntryResponse;
import com.base.dto.response.PageResponse;
import com.base.entity.ActionEntryActionType;
import com.base.service.ActionEntryService;
import com.base.util.ApiPageable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/action-entries")
@Tag(name = "Action Entries", description = "Record actual execution independently or against a plan")
public class ActionEntryController {
    private final ActionEntryService service;

    public ActionEntryController(ActionEntryService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Record an Action Entry; actionPlanId is optional")
    public ResponseEntity<ActionEntryResponse> create(@Valid @RequestBody ActionEntryCreateRequest request) {
        ActionEntryResponse r = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/action-entries/" + r.id())).body(r);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an owned Action Entry")
    public ActionEntryResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @GetMapping
    @Operation(summary = "List and filter owned Action Entries")
    public PageResponse<ActionEntryResponse> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
                                                  @RequestParam(defaultValue = "occurredAt") String sort, @RequestParam(defaultValue = "DESC") String direction,
                                                  @RequestParam(required = false) ActionEntryActionType actionType, @RequestParam(required = false) String q) {
        return service.list(actionType, q, ApiPageable.of(page, size, sort, direction, Set.of("occurredAt", "createdAt", "updatedAt", "actionType")));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an Action Entry")
    public ActionEntryResponse update(@PathVariable UUID id, @Valid @RequestBody ActionEntryRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an Action Entry")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
