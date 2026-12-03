package com.kubuci.hort.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

class OpenApiDocumentExportIntegrationTest extends PostgresIntegrationTest {

	@Autowired private MockMvc mockMvc;

	@Test
	void exportsGeneratedOpenApiDocumentForDriftChecks() throws Exception {
		String document = mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();

		Path output = Path.of("target/generated-openapi.json");
		Files.createDirectories(output.getParent());
		Files.writeString(output, document, StandardCharsets.UTF_8);
	}
}
