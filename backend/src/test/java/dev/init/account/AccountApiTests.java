package dev.init.account;

import java.util.List;
import java.util.Map;

import dev.init.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Accounts over HTTP: who may see what, CSRF on changes, and deleting an account. */
@IntegrationTest
@Transactional
class AccountApiTests {

	private static final ClientRegistration GITHUB = CommonOAuth2Provider.GITHUB.getBuilder("github")
		.clientId("test-client-id")
		.clientSecret("test-client-secret")
		.build();

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserAccountRepository users;

	@Test
	void anonymousVisitorsGet401OnTheirAccount() throws Exception {
		mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
	}

	@Test
	void thePublicApiNeedsNoSignIn() throws Exception {
		mockMvc.perform(get("/api/postings")).andExpect(status().isOk());
		mockMvc.perform(get("/api/skills")).andExpect(status().isOk()).andExpect(jsonPath("$[0]").value("Java"));
		mockMvc.perform(get("/api/auth/providers")).andExpect(status().isOk()).andExpect(jsonPath("$[0]").value("github"));
	}

	@Test
	void theFirstRequestOfASignedInUserCreatesTheAccount() throws Exception {
		mockMvc.perform(get("/api/me").with(githubUser(42, "denis", "Denis P")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.provider").value("github"))
			.andExpect(jsonPath("$.displayName").value("Denis P"))
			.andExpect(jsonPath("$.profile.skills").isEmpty());

		assertThat(users.findByProviderAndProviderUserId(AuthProvider.GITHUB, "42")).isPresent();
	}

	@Test
	void updatesTheProfileWithACsrfToken() throws Exception {
		mockMvc.perform(put("/api/me/profile").with(githubUser(42, "denis", "Denis P")).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"fieldOfStudy": "Computer Science", "studyYear": 3,
					 "skills": ["Java", "SQL", "Java"], "cities": [" Cluj-Napoca "]}
					"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.profile.fieldOfStudy").value("Computer Science"))
			.andExpect(jsonPath("$.profile.studyYear").value(3))
			.andExpect(jsonPath("$.profile.skills.length()").value(2))
			.andExpect(jsonPath("$.profile.cities[0]").value("Cluj-Napoca"));
	}

	@Test
	void remembersTheLanguageForAlertEmails() throws Exception {
		mockMvc.perform(get("/api/me").with(githubUser(42, "denis", "Denis P")))
			.andExpect(jsonPath("$.language").value("en"));

		mockMvc.perform(put("/api/me/language").with(githubUser(42, "denis", "Denis P")).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"language\": \"ro\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.language").value("ro"));
		mockMvc.perform(put("/api/me/language").with(githubUser(42, "denis", "Denis P")).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"language\": \"fr\"}"))
			.andExpect(status().isBadRequest());
	}

	@Test
	void aChangeWithoutCsrfTokenIsRefused() throws Exception {
		mockMvc.perform(put("/api/me/profile").with(githubUser(42, "denis", "Denis P"))
			.contentType(MediaType.APPLICATION_JSON)
			.content("{}")).andExpect(status().isForbidden());
	}

	@Test
	void rejectsSkillsOutsideTheVocabularyAndInvalidYears() throws Exception {
		mockMvc.perform(put("/api/me/profile").with(githubUser(42, "denis", "Denis P")).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"skills\": [\"Juggling\"]}")).andExpect(status().isBadRequest());
		mockMvc.perform(put("/api/me/profile").with(githubUser(42, "denis", "Denis P")).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"studyYear\": 9}")).andExpect(status().isBadRequest());
	}

	@Test
	void eachUserSeesOnlyTheirOwnProfile() throws Exception {
		mockMvc.perform(put("/api/me/profile").with(githubUser(42, "denis", "Denis P")).with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"fieldOfStudy\": \"Law\"}")).andExpect(status().isOk());

		mockMvc.perform(get("/api/me").with(githubUser(7, "ana", "Ana")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.displayName").value("Ana"))
			.andExpect(jsonPath("$.profile.fieldOfStudy").isEmpty());
	}

	@Test
	void deletingTheAccountRemovesIt() throws Exception {
		mockMvc.perform(get("/api/me").with(githubUser(42, "denis", "Denis P"))).andExpect(status().isOk());

		mockMvc.perform(delete("/api/me").with(githubUser(42, "denis", "Denis P")).with(csrf()))
			.andExpect(status().isNoContent());

		assertThat(users.findByProviderAndProviderUserId(AuthProvider.GITHUB, "42")).isEmpty();
	}

	/** A GitHub user as Spring Security sees it after login: the numeric id is the principal name. */
	private static RequestPostProcessor githubUser(int id, String login, String name) {
		return oauth2Login().clientRegistration(GITHUB)
			.oauth2User(new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("OAUTH2_USER")),
					Map.of("id", id, "login", login, "name", name), "id"));
	}

}
