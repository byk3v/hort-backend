package com.kubuci.hort.students.api;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kubuci.hort.services.StudentService;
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
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Validated
@Tag(name = "Students", description = "Student search, lookup and onboarding.")
public class StudentV1Controller {

	private final StudentService studentService;

	@GetMapping
	@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
	@Operation(operationId = "listStudents", summary = "List students", description = "Searches students in the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The matching students and pagination details.", useReturnTypeSchema = true)
	public ResponseEntity<PageResponse<StudentV1Dto>> list(
		@Parameter(description = "Substring matched against student first and last names.") @RequestParam(required = false) String name,
		@Parameter(description = "Restrict results to students in this group.") @RequestParam(required = false) UUID groupId,
		@Parameter(description = "Zero-based page index.") @RequestParam(defaultValue = "0") @Min(0) int page,
		@Parameter(description = "Page size, from 1 to 100.") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
		@Parameter(description = "Sort field and direction: firstName or lastName, followed by asc or desc.") @RequestParam(defaultValue = "lastName,asc") @Pattern(regexp = "(lastName|firstName),(asc|desc)") String sort) {
		return ResponseEntity.ok(studentService.listV1(name, groupId, page, size, sort));
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('HORT_ADMIN', 'ASSISTANT')")
	@Operation(operationId = "getStudentById", summary = "Get a student", description = "Returns one student in the authenticated Hort. Allowed roles: HORT_ADMIN and ASSISTANT.")
	@ApiResponse(responseCode = "200", description = "The requested student.", useReturnTypeSchema = true)
	public ResponseEntity<StudentV1Dto> getById(
		@Parameter(description = "UUID of the student.") @PathVariable UUID id) {
		return ResponseEntity.ok(studentService.getV1ById(id));
	}

	@PostMapping
	@PreAuthorize("hasRole('HORT_ADMIN')")
	@Operation(operationId = "onboardStudent", summary = "Onboard a student", description = "Creates a student with a group and collector authorizations. Allowed role: HORT_ADMIN.")
	@ApiResponse(responseCode = "201", description = "The student and onboarding relationships were created.", useReturnTypeSchema = true)
	public ResponseEntity<StudentV1Dto> create(@Valid @RequestBody StudentOnboardingV1Request request) {
		StudentV1Dto created = studentService.onboardV1(request);
		return ResponseEntity.created(URI.create("/api/v1/students/" + created.id()))
			.body(created);
	}
}
