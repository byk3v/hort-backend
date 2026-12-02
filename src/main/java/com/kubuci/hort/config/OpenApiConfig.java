package com.kubuci.hort.config;

import java.util.List;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

	private static final String PROBLEM_DETAIL_SCHEMA = "#/components/schemas/ProblemDetail";

	@Bean
	OpenAPI hortOpenApi() {
		return new OpenAPI()
			.info(new Info().title("HORT API")
				.version("v1")
				.description("HTTP API for HORT. The API version is represented by the /api/v1 route prefix."))
			.components(new Components().addSecuritySchemes("bearerAuth",
				new SecurityScheme().type(SecurityScheme.Type.HTTP)
					.scheme("bearer")
					.bearerFormat("JWT")))
			.addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
	}

	@Bean
	OpenApiCustomizer hortApiResponses() {
		return openApi -> {
			openApi.getComponents().addSchemas("ProblemDetail", problemDetailSchema());
			openApi.getPaths().forEach((path, pathItem) -> {
				if (!path.startsWith("/api/v1/"))
					return;
				pathItem.readOperationsMap().forEach((method, operation) -> {
					normalizeSuccessResponse(path, method, operation);
					addErrorResponses(path, method, operation);
				});
			});
		};
	}

	private static void normalizeSuccessResponse(String path, PathItem.HttpMethod method, Operation operation) {
		String successCode = switch (method) {
			case GET -> "200";
			case POST -> "201";
			case PUT -> path.startsWith("/api/v1/groups/") || path.endsWith("/revoke") ? "204" : "200";
			case DELETE -> "204";
			default -> "200";
		};
		ApiResponse success = operation.getResponses().remove(successCode);
		if (success == null && !successCode.equals("200")) {
			success = operation.getResponses().remove("200");
		}
		if (successCode.equals("204")) {
			success = new ApiResponse().description("The operation completed successfully with no response body.");
		}
		else if (success == null) {
			success = new ApiResponse();
		}
		if (success.getDescription() == null) {
			success.setDescription(switch (successCode) {
				case "201" -> "The resource was created successfully.";
				case "204" -> "The operation completed successfully with no response body.";
				default -> "The request completed successfully.";
			});
		}
		if (!successCode.equals("204") && success.getContent() != null) {
			io.swagger.v3.oas.models.media.MediaType wildcard = success.getContent().remove("*/*");
			if (wildcard != null) {
				success.getContent().addMediaType(MediaType.APPLICATION_JSON_VALUE, wildcard);
			}
		}
		operation.getResponses().addApiResponse(successCode, success);
	}

	private static void addErrorResponses(String path, PathItem.HttpMethod method, Operation operation) {
		ApiResponses responses = operation.getResponses();
		addProblemResponse(responses, "401", "A valid bearer token is required.");
		addProblemResponse(responses, "403", "The authenticated user does not have permission for this operation.");
		addProblemResponse(responses, "500", "An unexpected error occurred. The response omits sensitive details.");

		boolean hasInputs = operation.getRequestBody() != null
			|| (operation.getParameters() != null && !operation.getParameters().isEmpty());
		if (hasInputs) {
			addProblemResponse(responses, "400", "The request body or one or more request values are invalid.");
		}
		if (path.contains("{") || operation.getRequestBody() != null) {
			addProblemResponse(responses, "404", "A referenced resource does not exist in the authenticated Hort.");
		}
		if (method == PathItem.HttpMethod.POST || method == PathItem.HttpMethod.PUT
			|| method == PathItem.HttpMethod.DELETE) {
			addProblemResponse(responses, "409",
				"The operation conflicts with the current resource or business state.");
		}
	}

	private static void addProblemResponse(ApiResponses responses, String status, String description) {
		responses.addApiResponse(status, new ApiResponse().description(description)
			.content(new Content().addMediaType(MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				new io.swagger.v3.oas.models.media.MediaType()
					.schema(new Schema<>().$ref(PROBLEM_DETAIL_SCHEMA)))));
	}

	private static Schema<?> problemDetailSchema() {
		ObjectSchema fieldError = new ObjectSchema();
		fieldError.addProperty("field", new StringSchema());
		fieldError.addProperty("message", new StringSchema());
		ObjectSchema problem = new ObjectSchema();
		problem.addProperty("type", new StringSchema().format("uri"));
		problem.addProperty("title", new StringSchema());
		problem.addProperty("status", new IntegerSchema());
		problem.addProperty("detail", new StringSchema());
		problem.addProperty("instance", new StringSchema().format("uri"));
		problem.addProperty("code", new StringSchema());
		problem.addProperty("traceId", new StringSchema().format("uuid"));
		problem.addProperty("fieldErrors", new ArraySchema().items(fieldError));
		problem.setRequired(List.of("type", "title", "status", "detail", "instance", "code", "traceId"));
		return problem;
	}
}
