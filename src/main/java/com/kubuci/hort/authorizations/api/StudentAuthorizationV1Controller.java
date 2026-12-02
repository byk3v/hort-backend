package com.kubuci.hort.authorizations.api;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kubuci.hort.authorizations.application.StudentAuthorizationService;
import com.kubuci.hort.shared.api.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/student-authorizations")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
@Tag(name = "Student authorizations", description = "Pickup rights and self-dismissal authorizations.")
public class StudentAuthorizationV1Controller {

	private final StudentAuthorizationService service;

	@GetMapping
	@Operation(operationId = "listStudentAuthorizations", summary = "List student authorizations", description = "Lists authorizations for the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The matching authorizations and pagination details.", useReturnTypeSchema = true)
	public ResponseEntity<PageResponse<StudentAuthorizationDto>> list(
		@Parameter(description = "Derived authorization state to filter by, or ALL.") @RequestParam(defaultValue = "ACTIVE") @Pattern(regexp = "ACTIVE|SCHEDULED|EXPIRED|REVOKED|ALL") String status,
		@Parameter(description = "Restrict results to one student.") @RequestParam(required = false) UUID studentId,
		@Parameter(description = "Zero-based page index.") @RequestParam(defaultValue = "0") @Min(0) int page,
		@Parameter(description = "Page size, from 1 to 100.") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return ResponseEntity.ok(service.list(status, studentId, page, size));
	}

	@GetMapping("/{kind}/{id}")
	@Operation(operationId = "getStudentAuthorization", summary = "Get a student authorization", description = "Returns one pickup right or self-dismissal authorization. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The requested student authorization.", useReturnTypeSchema = true)
	public ResponseEntity<StudentAuthorizationDto> get(
		@Parameter(description = "Authorization type: PICKUP_RIGHT or SELF_DISMISSAL.") @PathVariable StudentAuthorizationKind kind,
		@Parameter(description = "UUID of the authorization.") @PathVariable UUID id) {
		return ResponseEntity.ok(service.get(kind, id));
	}

	@PostMapping
	@Operation(operationId = "createStudentAuthorization", summary = "Create a student authorization", description = "Creates a pickup right or self-dismissal authorization in the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "201", description = "The student authorization was created.", useReturnTypeSchema = true)
	public ResponseEntity<StudentAuthorizationDto> create(
		@Valid @RequestBody StudentAuthorizationCreateRequest request) {
		StudentAuthorizationDto created = service.create(request);
		return ResponseEntity.created(URI.create("/api/v1/student-authorizations/" + created.kind() + "/"
			+ created.id())).body(created);
	}

	@PutMapping("/{kind}/{id}/revoke")
	@Operation(operationId = "revokeStudentAuthorization", summary = "Revoke a student authorization", description = "Revokes a pickup right or self-dismissal authorization. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "204", description = "The authorization was revoked.")
	public ResponseEntity<Void> revoke(
		@Parameter(description = "Authorization type: PICKUP_RIGHT or SELF_DISMISSAL.") @PathVariable StudentAuthorizationKind kind,
		@Parameter(description = "UUID of the authorization.") @PathVariable UUID id) {
		service.revoke(kind, id);
		return ResponseEntity.noContent().build();
	}
}
