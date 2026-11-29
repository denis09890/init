package dev.init.alert;

import java.time.Instant;

import dev.init.IntegrationTest;
import dev.init.company.Company;
import dev.init.company.CompanyRepository;
import dev.init.company.CompanySource;
import dev.init.company.CompanySourceRepository;
import dev.init.posting.PostingRepository;
import dev.init.source.SourceRegion;
import dev.init.source.SourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static dev.init.TestData.githubUser;
import static dev.init.TestData.internship;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Saved searches over HTTP. */
@IntegrationTest
@Transactional
class SavedSearchApiTests {

	private static final Instant OLD = Instant.parse("2026-11-01T10:00:00Z");

	private static final RequestPostProcessor WITHOUT_EMAIL = githubUser(201, null);

	private static final RequestPostProcessor WITH_EMAIL = githubUser(202, "student@example.com");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper mapper;

	@Autowired
	private CompanyRepository companies;

	@Autowired
	private CompanySourceRepository sources;

	@Autowired
	private PostingRepository postings;

	private CompanySource source;

	@BeforeEach
	void setUp() {
		source = sources.save(new CompanySource(companies.save(new Company("Acme", "acme", null)), SourceType.GREENHOUSE,
				"acme", SourceRegion.GLOBAL));
		postings.save(internship(source, "1", "Java Intern", OLD, OLD));
	}

	@Test
	void countsThePostingsThatAreNewSinceTheSearchWasLastOpened() throws Exception {
		create(WITHOUT_EMAIL, "Java in Cluj", "q=java&city=cluj", false).andExpect(status().isCreated())
			.andExpect(jsonPath("$.newPostings").value(0));

		// first seen after the search was saved
		Instant later = Instant.now().plusSeconds(3600);
		postings.save(internship(source, "2", "Java Intern II", later, later));
		postings.save(internship(source, "3", "Python Intern", later, later));

		mockMvc.perform(get("/api/me/searches").with(WITHOUT_EMAIL))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].name").value("Java in Cluj"))
			.andExpect(jsonPath("$[0].query").value("q=java&city=cluj"))
			.andExpect(jsonPath("$[0].newPostings").value(1));
	}

	@Test
	void openingASearchClearsItsNewPostings() throws Exception {
		long id = idOf(create(WITHOUT_EMAIL, "All", "", false));
		Thread.sleep(20);
		Instant seen = Instant.now();
		postings.save(internship(source, "2", "Java Intern II", seen, seen));
		Thread.sleep(20);
		mockMvc.perform(get("/api/me/searches").with(WITHOUT_EMAIL)).andExpect(jsonPath("$[0].newPostings").value(1));

		mockMvc.perform(post("/api/me/searches/{id}/viewed", id).with(WITHOUT_EMAIL).with(csrf()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.newPostings").value(0));
	}

	@Test
	void updatesAndDeletesASearch() throws Exception {
		long id = idOf(create(WITH_EMAIL, "Java", "q=java", false));

		mockMvc.perform(put("/api/me/searches/{id}", id).with(WITH_EMAIL).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body("Java internships", "q=java&type=INTERNSHIP", true)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Java internships"))
			.andExpect(jsonPath("$.emailAlerts").value(true));

		mockMvc.perform(delete("/api/me/searches/{id}", id).with(WITH_EMAIL).with(csrf())).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/me/searches").with(WITH_EMAIL)).andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void alertsNeedAnEmailAddress() throws Exception {
		create(WITHOUT_EMAIL, "Java", "q=java", true).andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("no email address")));
		create(WITH_EMAIL, "Java", "q=java", true).andExpect(status().isCreated());
	}

	@Test
	void rejectsInvalidSearches() throws Exception {
		create(WITHOUT_EMAIL, "Bad", "salary=5000", false).andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.detail").value("Unknown search parameter: salary"));
		create(WITHOUT_EMAIL, " ", "q=java", false).andExpect(status().isBadRequest());
	}

	@Test
	void aUserCannotTouchAnotherUsersSearch() throws Exception {
		long id = idOf(create(WITH_EMAIL, "Mine", "q=java", false));

		mockMvc.perform(delete("/api/me/searches/{id}", id).with(WITHOUT_EMAIL).with(csrf())).andExpect(status().isNotFound());
		mockMvc.perform(get("/api/me/searches").with(WITHOUT_EMAIL)).andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void needsASignedInUser() throws Exception {
		mockMvc.perform(get("/api/me/searches")).andExpect(status().isUnauthorized());
	}

	private ResultActions create(RequestPostProcessor user, String name, String query, boolean alerts) throws Exception {
		return mockMvc.perform(post("/api/me/searches").with(user).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body(name, query, alerts)));
	}

	private String body(String name, String query, boolean alerts) {
		return mapper.writeValueAsString(new SavedSearchRequest(name, query, alerts));
	}

	private long idOf(ResultActions result) throws Exception {
		return mapper.readTree(result.andReturn().getResponse().getContentAsString()).get("id").asLong();
	}

}
