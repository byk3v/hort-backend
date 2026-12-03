package com.kubuci.hort.collectors.api;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kubuci.hort.services.CollectorService;
import com.kubuci.hort.shared.api.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/collectors")
@RequiredArgsConstructor
@Validated
@Tag(name = "Collectors", description = "Collector records used for student pickup.")
public class CollectorV1Controller {

	private final CollectorService collectorService;

	@GetMapping
	@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
	@Operation(operationId = "listCollectors", summary = "List collectors", description = "Searches collectors in the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The matching collectors and pagination details.", useReturnTypeSchema = true)
	public ResponseEntity<PageResponse<CollectorV1Dto>> list(
		@Parameter(description = "Substring matched against collector first and last names.") @RequestParam(required = false) String name,
		@Parameter(description = "Zero-based page index.") @RequestParam(defaultValue = "0") @Min(0) int page,
		@Parameter(description = "Page size, from 1 to 100.") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return ResponseEntity.ok(collectorService.listV1(name, page, size));
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
	@Operation(operationId = "getCollectorById", summary = "Get a collector", description = "Returns one collector in the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The requested collector.", useReturnTypeSchema = true)
	public ResponseEntity<CollectorV1Dto> getById(
		@Parameter(description = "UUID of the collector.") @PathVariable UUID id) {
		return ResponseEntity.ok(collectorService.getV1ById(id));
	}

	@PostMapping
	@PreAuthorize("hasRole('HORT_ADMIN')")
	@Operation(operationId = "createCollector", summary = "Create a collector", description = "Creates a collector in the authenticated Hort. Allowed role: HORT_ADMIN.")
	@ApiResponse(responseCode = "201", description = "The collector was created.", useReturnTypeSchema = true)
	public ResponseEntity<CollectorV1Dto> create(@Valid @RequestBody CollectorWriteRequest request) {
		CollectorV1Dto created = collectorService.createV1(request);
		return ResponseEntity.created(URI.create("/api/v1/collectors/" + created.id()))
			.body(created);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('HORT_ADMIN')")
	@Operation(operationId = "updateCollector", summary = "Update a collector", description = "Updates a collector in the authenticated Hort. Allowed role: HORT_ADMIN.")
	@ApiResponse(responseCode = "200", description = "The updated collector.", useReturnTypeSchema = true)
	public ResponseEntity<CollectorV1Dto> update(
		@Parameter(description = "UUID of the collector.") @PathVariable UUID id,
		@Valid @RequestBody CollectorWriteRequest request) {
		return ResponseEntity.ok(collectorService.updateV1(id, request));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('HORT_ADMIN')")
	@Operation(operationId = "deleteCollector", summary = "Delete a collector", description = "Deletes a collector in the authenticated Hort. Allowed role: HORT_ADMIN.")
	@ApiResponse(responseCode = "204", description = "The collector was deleted.")
	public ResponseEntity<Void> delete(@Parameter(description = "UUID of the collector.") @PathVariable UUID id) {
		collectorService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
