package dev.init.common;

import dev.init.IntegrationTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class FrontendRoutesControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@ValueSource(strings = { "/postings/42", "/unknown-page" })
	void frontendRoutesLoadTheFrontend(String path) throws Exception {
		mockMvc.perform(get(path)).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/api/postings/not-a-number", "/assets/missing.js" })
	void theApiAndFilesAreNotTakenOver(String path) throws Exception {
		mockMvc.perform(get(path)).andExpect(forwardedUrl(null));
	}

}
