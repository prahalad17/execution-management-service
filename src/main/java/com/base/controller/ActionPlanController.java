package com.base.controller;

import com.base.enums.ActionPlanIntentionType;
import com.base.enums.ActionPlanStatus;
import com.base.service.ActionPlanService;
import com.base.dto.request.*;
import com.base.dto.response.*;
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
@RequestMapping("/api/v1/action-plans")
@Tag(name="Action Plans", description="Manage intended execution and its lifecycle")
public class ActionPlanController {
    private final ActionPlanService service;
    public ActionPlanController(ActionPlanService service) { this.service=service; }
    @PostMapping @Operation(summary="Create an Action Plan")
    public ResponseEntity<ActionPlanResponse> create(@Valid @RequestBody ActionPlanCreateRequest request) { ActionPlanResponse r=service.create(request); return ResponseEntity.created(URI.create("/api/v1/action-plans/"+r.id())).body(r); }
    @GetMapping("/{id}") @Operation(summary="Get an owned Action Plan")
    public ActionPlanResponse get(@PathVariable UUID id) { return service.get(id); }
    @GetMapping @Operation(summary="List and filter owned Action Plans")
    public PageResponse<ActionPlanResponse> list(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size,
                                                 @RequestParam(defaultValue="executionStartAt") String sort, @RequestParam(defaultValue="DESC") String direction,
                                                 @RequestParam(required=false) ActionPlanStatus status, @RequestParam(required=false) ActionPlanIntentionType intentionType,
                                                 @RequestParam(required=false) String q) {
        return service.list(status,intentionType,q,ApiPageable.of(page,size,sort,direction,Set.of("executionStartAt","createdAt","updatedAt","actionPlanStatus")));
    }
    @PutMapping("/{id}") @Operation(summary="Update an Action Plan")
    public ActionPlanResponse update(@PathVariable UUID id,@Valid @RequestBody ActionPlanRequest request) { return service.update(id,request); }
    @PatchMapping("/{id}/actionPlanStatus") @Operation(summary="Transition an active Action Plan to a terminal actionPlanStatus")
    public ActionPlanResponse changeStatus(@PathVariable UUID id,@Valid @RequestBody StatusChangeRequest request) { return service.changeStatus(id,request); }
    @DeleteMapping("/{id}") @Operation(summary="Delete an Action Plan; linked entries remain")
    public ResponseEntity<Void> delete(@PathVariable UUID id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
