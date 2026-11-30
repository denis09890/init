package dev.init.match;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import dev.init.IntegrationTest;
import dev.init.classification.Classification;
import dev.init.classification.Domain;
import dev.init.classification.OpportunityType;
import dev.init.classification.Seniority;
import dev.init.company.Company;
import dev.init.company.CompanyRepository;
import dev.init.company.CompanySource;
import dev.init.company.CompanySourceRepository;
import dev.init.posting.Posting;
import dev.init.posting.PostingRepository;
import dev.init.source.RemoteType;
import dev.init.source.SourceRegion;
import dev.init.source.SourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Match scores over HTTP, for a signed-in user with a profile. */
@IntegrationTest
@Transactional
class MatchApiTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CompanyRepository companies;

	@Autowired
	private CompanySourceRepository sources;

	@Autowired
	private PostingRepository postings;

	private Posting javaIntern;

	private Posting accountant;

	@BeforeEach
	void setUp() throws Exception {
		CompanySource source = sources.save(new CompanySource(companies.save(new Company("Acme", "acme", null)),
				SourceType.GREENHOUSE, "acme", SourceRegion.GLOBAL));
		javaIntern = save(source, "1", "Java Intern", OpportunityType.INTERNSHIP, Domain.SOFTWARE, List.of("Java", "SQL"));
		accountant = save(source, "2", "Junior Accountant", OpportunityType.JUNIOR, Domain.FINANCE, List.of("Excel"));
		mockMvc.perform(put("/api/me/profile").with(user()).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"fieldOfStudy": "Computer Science", "studyYear": 3, "skills": ["Java", "SQL"],
					 "cities": ["Cluj-Napoca"]}
					""")).andExpect(status().isOk());
	}

	@Test
	void scoresThePostingsOnScreen() throws Exception {
		mockMvc.perform(get("/api/me/matches").param("ids", javaIntern.getId() + "," + accountant.getId()).with(user()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[?(@.postingId == %d)].score".formatted(javaIntern.getId())).value(100))
			.andExpect(jsonPath("$[?(@.postingId == %d)].missingSkills[0]".formatted(accountant.getId())).value("Excel"));
	}

	@Test
	void recommendsTheBestMatchesFirst() throws Exception {
		mockMvc.perform(get("/api/me/recommendations").with(user()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].posting.title").value("Java Intern"))
			.andExpect(jsonPath("$[0].match.score").value(100))
			.andExpect(jsonPath("$[0].match.reasons[0].code").value("SKILLS_HAVE"))
			.andExpect(jsonPath("$[0].match.reasons[0].values[1]").value("SQL"))
			.andExpect(jsonPath("$[1].posting.title").value("Junior Accountant"));
	}

	@Test
	void scoresNeedASignedInUser() throws Exception {
		mockMvc.perform(get("/api/me/recommendations")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/me/matches").param("ids", "1")).andExpect(status().isUnauthorized());
	}

	@Test
	void rejectsSizesOutOfRange() throws Exception {
		mockMvc.perform(get("/api/me/recommendations").param("size", "500").with(user()))
			.andExpect(status().isBadRequest());
	}

	private Posting save(CompanySource source, String externalId, String title, OpportunityType type, Domain domain,
			List<String> skills) {
		Posting posting = new Posting(source, externalId, title, "https://example.com/" + externalId,
				List.of("Cluj-Napoca"), RemoteType.HYBRID, "Join us.", Instant.parse("2026-11-20T10:00:00Z"),
				"hash-" + externalId, Instant.parse("2026-11-20T10:00:00Z"));
		posting.applyClassification(new Classification(true, type, domain, Seniority.ENTRY, true, "en", null,
				List.of()));
		posting.applySkills(skills);
		return postings.save(posting);
	}

	private static RequestPostProcessor user() {
		return oauth2Login()
			.clientRegistration(CommonOAuth2Provider.GITHUB.getBuilder("github")
				.clientId("test-client-id")
				.clientSecret("test-client-secret")
				.build())
			.oauth2User(new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("OAUTH2_USER")),
					Map.of("id", 42, "login", "denis", "name", "Denis"), "id"));
	}

}
