package dev.init.tracker;

import java.time.Instant;

import dev.init.IntegrationTest;
import dev.init.account.UserAccountRepository;
import dev.init.company.Company;
import dev.init.company.CompanyRepository;
import dev.init.company.CompanySource;
import dev.init.company.CompanySourceRepository;
import dev.init.posting.Posting;
import dev.init.posting.PostingRepository;
import dev.init.source.SourceRegion;
import dev.init.source.SourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static dev.init.TestData.githubUser;
import static dev.init.TestData.internship;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The application tracker over HTTP. */
@IntegrationTest
@Transactional
class ApplicationApiTests {

	private static final Instant SEEN = Instant.parse("2026-11-20T10:00:00Z");

	private static final RequestPostProcessor ANA = githubUser(101, null);

	private static final RequestPostProcessor BOB = githubUser(102, null);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CompanyRepository companies;

	@Autowired
	private CompanySourceRepository sources;

	@Autowired
	private PostingRepository postings;

	@Autowired
	private UserAccountRepository users;

	@Autowired
	private JdbcClient jdbc;

	private long postingId;

	@BeforeEach
	void setUp() {
		CompanySource source = sources.save(new CompanySource(companies.save(new Company("Acme", "acme", null)),
				SourceType.GREENHOUSE, "acme", SourceRegion.GLOBAL));
		Posting posting = postings.save(internship(source, "1", "Java Intern", SEEN, SEEN));
		postingId = posting.getId();
	}

	@Test
	void tracksAPostingThroughItsStages() throws Exception {
		save(ANA, "SAVED", null).andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("SAVED"))
			.andExpect(jsonPath("$.posting.title").value("Java Intern"));
		save(ANA, "INTERVIEW", "  Technical interview on Monday  ").andExpect(status().isOk());

		mockMvc.perform(get("/api/me/applications").with(ANA))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].status").value("INTERVIEW"))
			.andExpect(jsonPath("$[0].note").value("Technical interview on Monday"))
			.andExpect(jsonPath("$[0].posting.id").value(postingId));

		mockMvc.perform(delete("/api/me/applications/{id}", postingId).with(ANA).with(csrf()))
			.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/me/applications").with(ANA)).andExpect(jsonPath("$.length()").value(0));
		mockMvc.perform(delete("/api/me/applications/{id}", postingId).with(ANA).with(csrf()))
			.andExpect(status().isNotFound());
	}

	@Test
	void eachUserSeesOnlyTheirOwnList() throws Exception {
		save(ANA, "APPLIED", "private").andExpect(status().isOk());

		mockMvc.perform(get("/api/me/applications").with(BOB)).andExpect(jsonPath("$.length()").value(0));
		mockMvc.perform(delete("/api/me/applications/{id}", postingId).with(BOB).with(csrf()))
			.andExpect(status().isNotFound());
	}

	@Test
	void rejectsUnknownPostingsAndInvalidBodies() throws Exception {
		mockMvc.perform(put("/api/me/applications/{id}", 999_999).with(ANA).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"status\": \"SAVED\"}")).andExpect(status().isNotFound());
		mockMvc.perform(put("/api/me/applications/{id}", postingId).with(ANA).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"status\": \"HIRED\"}")).andExpect(status().isBadRequest());
		mockMvc.perform(put("/api/me/applications/{id}", postingId).with(ANA).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{}")).andExpect(status().isBadRequest());
	}

	@Test
	void needsASignedInUserAndTheCsrfToken() throws Exception {
		mockMvc.perform(get("/api/me/applications")).andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/me/applications/{id}", postingId).with(ANA)
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"status\": \"SAVED\"}")).andExpect(status().isForbidden());
	}

	@Test
	void deletingTheAccountDeletesItsApplications() throws Exception {
		save(ANA, "APPLIED", null).andExpect(status().isOk());

		mockMvc.perform(delete("/api/me").with(ANA).with(csrf())).andExpect(status().isNoContent());
		users.flush();

		assertThat(jdbc.sql("select count(*) from applications").query(Long.class).single()).isZero();
	}

	private org.springframework.test.web.servlet.ResultActions save(RequestPostProcessor user, String status, String note)
			throws Exception {
		String body = note == null ? "{\"status\": \"%s\"}".formatted(status)
				: "{\"status\": \"%s\", \"note\": \"%s\"}".formatted(status, note);
		return mockMvc.perform(put("/api/me/applications/{id}", postingId).with(user).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body));
	}

}
