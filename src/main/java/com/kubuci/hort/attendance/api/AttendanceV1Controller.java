package com.kubuci.hort.attendance.api;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kubuci.hort.attendance.application.AttendanceService;
import com.kubuci.hort.shared.api.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
@Tag(name = "Attendance", description = "Daily check-in and student checkout operations.")
public class AttendanceV1Controller {

	private final AttendanceService service;

	@GetMapping("/check-in-candidates")
	@Operation(operationId = "listCheckInCandidates", summary = "List check-in candidates", description = "Searches students eligible to check in for the current Hort day. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The matching students and pagination details.", useReturnTypeSchema = true)
	public ResponseEntity<PageResponse<AttendanceStudentDto>> candidates(
		@Parameter(description = "Optional name search, up to 100 characters.") @RequestParam(required = false) @Size(max = 100) String q,
		@Parameter(description = "Zero-based page index.") @RequestParam(defaultValue = "0") @Min(0) int page,
		@Parameter(description = "Page size, from 1 to 100.") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return ResponseEntity.ok(service.checkInCandidates(q, page, size));
	}

	@PostMapping("/check-ins")
	@Operation(operationId = "checkInStudent", summary = "Check in a student", description = "Starts the student's attendance session for the current Hort day. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "201", description = "The attendance session was created.", useReturnTypeSchema = true)
	public ResponseEntity<AttendanceSessionDto> checkIn(@Valid @RequestBody CheckInRequest request) {
		AttendanceSessionDto created = service.checkIn(request);
		return ResponseEntity.created(URI.create("/api/v1/attendance/sessions/" + created.id())).body(created);
	}

	@GetMapping("/present-students")
	@Operation(operationId = "listPresentStudents", summary = "List present students", description = "Searches students with an open attendance session and their current pickup eligibility. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The matching present students and pagination details.", useReturnTypeSchema = true)
	public ResponseEntity<PageResponse<PresentStudentDto>> present(
		@Parameter(description = "Optional name search, up to 100 characters.") @RequestParam(required = false) @Size(max = 100) String q,
		@Parameter(description = "Zero-based page index.") @RequestParam(defaultValue = "0") @Min(0) int page,
		@Parameter(description = "Page size, from 1 to 100.") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return ResponseEntity.ok(service.presentStudents(q, page, size));
	}

	@PostMapping("/check-outs")
	@Operation(operationId = "checkOutStudent", summary = "Check out a student", description = "Closes an attendance session using a valid pickup right or self-dismissal. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "201", description = "The checkout record was created.", useReturnTypeSchema = true)
	public ResponseEntity<AttendanceCheckOutDto> checkOut(
		@Valid @RequestBody AttendanceCheckOutRequest request) {
		AttendanceCheckOutDto created = service.checkOut(request);
		return ResponseEntity.created(URI.create("/api/v1/attendance/check-outs/" + created.id())).body(created);
	}
}
