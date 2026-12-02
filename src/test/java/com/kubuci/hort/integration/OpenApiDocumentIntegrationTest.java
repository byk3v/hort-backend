package com.kubuci.hort.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class OpenApiDocumentIntegrationTest extends PostgresIntegrationTest {

	@Autowired private MockMvc mockMvc;

	@Autowired private ObjectMapper objectMapper;

	@Test
	void openApiDocumentDescribesOperationsSecurityAndProblemDetails() throws Exception {
		MvcResult result = mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.info.title").value("HORT API"))
			.andExpect(jsonPath("$.info.version").value("v1"))
			.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
			.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
			.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
			.andExpect(jsonPath("$.security[0].bearerAuth").exists())
			.andExpect(jsonPath("$.paths['/api/v1/groups'].get.operationId").value("listGroups"))
			.andExpect(jsonPath("$.paths['/api/v1/groups'].post.requestBody.content['application/json'].schema['$ref']")
				.value("#/components/schemas/GroupSaveRequest"))
			.andExpect(jsonPath("$.components.schemas.GroupSaveRequest.properties.name.maxLength").value(160))
			.andExpect(jsonPath("$.paths['/api/v1/groups/{id}'].put.responses['204'].content").doesNotExist())
			.andExpect(jsonPath(
				"$.paths['/api/v1/groups'].get.responses['401'].content['application/problem+json'].schema['$ref']")
				.value("#/components/schemas/ProblemDetail"))
			.andExpect(jsonPath(
				"$.paths['/api/v1/students'].get.responses['400'].content['application/problem+json'].schema['$ref']")
				.value("#/components/schemas/ProblemDetail"))
			.andExpect(jsonPath(
				"$.paths['/api/v1/groups'].post.responses['409'].content['application/problem+json'].schema['$ref']")
				.value("#/components/schemas/ProblemDetail"))
			.andExpect(
				jsonPath("$.components.schemas.ProblemDetail.properties.fieldErrors.items.properties.field").exists())
			.andReturn();

		JsonNode document = objectMapper.readTree(result.getResponse().getContentAsString());
		boolean sortParameterIsExplained = false;
		for (JsonNode parameter : document.at("/paths/~1api~1v1~1students/get/parameters")) {
			if (parameter.path("name").asText().equals("sort")) {
				sortParameterIsExplained = parameter.path("description").asText().contains("Sort field and direction");
			}
		}
		assertTrue(sortParameterIsExplained, "The student sort parameter must be documented");
		JsonNode paths = document.path("paths");
		Set<String> operationIds = new HashSet<>();
		paths.elements().forEachRemaining(path -> path.elements().forEachRemaining(operation -> {
			JsonNode operationId = operation.get("operationId");
			assertTrue(operationId != null && operationIds.add(operationId.asText()),
				"Every API operation must have a unique operationId");
			String id = operationId.asText();
			String successCode = successCode(id);
			JsonNode responses = operation.path("responses");
			assertTrue(responses.has(successCode), id + " must document its success status");
			if (successCode.equals("204")) {
				assertTrue(!responses.path(successCode).has("content"), id + " must not document a response body");
			}
			else {
				assertTrue(responses.path(successCode).path("content").has("application/json"),
					id + " must document its JSON response schema");
			}
			assertTrue(responses.has("401") && responses.has("403") && responses.has("500"),
				id + " must document authentication, authorization and unexpected errors");
			if (requestBodyExpected(id)) {
				assertTrue(operation.path("requestBody").path("content").path("application/json").has("schema"),
					id + " must document its JSON request schema");
			}
		}));
		assertEquals(Set.of(
			"listGroups", "getGroupById", "createGroup", "updateGroup", "deleteGroup",
			"listStudents", "getStudentById", "onboardStudent",
			"listCollectors", "getCollectorById", "createCollector", "updateCollector", "deleteCollector",
			"listStudentAuthorizations", "getStudentAuthorization", "createStudentAuthorization",
			"revokeStudentAuthorization", "listCheckInCandidates", "checkInStudent", "listPresentStudents",
			"checkOutStudent", "getCurrentUser"), operationIds);
	}

	private static String successCode(String operationId) {
		return switch (operationId) {
			case "createGroup", "onboardStudent", "createCollector", "createStudentAuthorization",
				"checkInStudent", "checkOutStudent" -> "201";
			case "updateGroup", "deleteGroup", "deleteCollector", "revokeStudentAuthorization" -> "204";
			default -> "200";
		};
	}

	private static boolean requestBodyExpected(String operationId) {
		return switch (operationId) {
			case "createGroup", "updateGroup", "onboardStudent", "createCollector", "updateCollector",
				"createStudentAuthorization", "checkInStudent", "checkOutStudent" -> true;
			default -> false;
		};
	}

	@Test
	void openApiDocumentCanBeReadWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk());
	}

	@Test
	void swaggerUiCanBeLoadedWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/swagger-ui/index.html"))
			.andExpect(status().isOk());
	}
}
