package com.kubuci.hort.identity.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kubuci.hort.identity.application.CurrentUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
@Tag(name = "Identity", description = "Authenticated user and current Hort context.")
public class CurrentUserV1Controller {

	private final CurrentUserService currentUserService;

	@GetMapping
	@PreAuthorize("isAuthenticated()")
	@Operation(operationId = "getCurrentUser", summary = "Get the current user", description = "Returns the authenticated username and server-resolved Hort identity.")
	@ApiResponse(responseCode = "200", description = "The current user and Hort context.", useReturnTypeSchema = true)
	public CurrentUserDto getCurrentUser() {
		return currentUserService.getCurrentUser();
	}
}
