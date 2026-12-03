package com.kubuci.hort.groups.api;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kubuci.hort.dto.GroupDto;
import com.kubuci.hort.dto.GroupSaveRequest;
import com.kubuci.hort.dto.GroupUpdateRequest;
import com.kubuci.hort.services.GroupService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
@Tag(name = "Groups", description = "Hort group management.")
public class GroupV1Controller {

	private final GroupService groupService;

	@GetMapping
	@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
	@Operation(operationId = "listGroups", summary = "List groups", description = "Returns groups for the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The groups in the authenticated Hort.", useReturnTypeSchema = true)
	public ResponseEntity<List<GroupDto>> list() {
		return ResponseEntity.ok(groupService.list());
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
	@Operation(operationId = "getGroupById", summary = "Get a group", description = "Returns one group in the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The requested group.", useReturnTypeSchema = true)
	public ResponseEntity<GroupDto> getById(@Parameter(description = "UUID of the group.") @PathVariable UUID id) {
		return ResponseEntity.ok(groupService.getById(id));
	}

	@PostMapping
	@PreAuthorize("hasRole('HORT_ADMIN')")
	@Operation(operationId = "createGroup", summary = "Create a group", description = "Creates a group in the authenticated Hort. Allowed role: HORT_ADMIN.")
	@ApiResponse(responseCode = "201", description = "The group was created.", content = @Content(mediaType = "application/json"), useReturnTypeSchema = true)
	public ResponseEntity<GroupDto> create(@Valid @RequestBody GroupSaveRequest request) {
		GroupDto created = groupService.create(request);
		return ResponseEntity.created(URI.create("/api/v1/groups/" + created.id()))
			.body(created);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('HORT_ADMIN')")
	@Operation(operationId = "updateGroup", summary = "Update a group", description = "Replaces the name of a group in the authenticated Hort. Allowed role: HORT_ADMIN.")
	@ApiResponse(responseCode = "204", description = "The group was updated.")
	public ResponseEntity<Void> update(@Parameter(description = "UUID of the group.") @PathVariable UUID id,
		@Valid @RequestBody GroupUpdateRequest request) {
		groupService.update(id, request);
		return ResponseEntity.noContent()
			.build();
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('HORT_ADMIN')")
	@Operation(operationId = "deleteGroup", summary = "Delete a group", description = "Deletes a group in the authenticated Hort. Allowed role: HORT_ADMIN.")
	@ApiResponse(responseCode = "204", description = "The group was deleted.")
	public ResponseEntity<Void> delete(@Parameter(description = "UUID of the group.") @PathVariable UUID id) {
		groupService.delete(id);
		return ResponseEntity.noContent()
			.build();
	}
}
