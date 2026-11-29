package dev.init;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.init.classification.Classification;
import dev.init.classification.Domain;
import dev.init.classification.OpportunityType;
import dev.init.classification.Seniority;
import dev.init.company.CompanySource;
import dev.init.posting.Posting;
import dev.init.source.RemoteType;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;

/** Shared builders for tests of the signed-in features. */
public final class TestData {

	private TestData() {
	}

	/** A request signed in as GitHub user {@code id}; {@code email} may be null (GitHub hides it by default). */
	public static RequestPostProcessor githubUser(int id, String email) {
		Map<String, Object> attributes = new HashMap<>(Map.of("id", id, "login", "user" + id, "name", "User " + id));
		if (email != null) {
			attributes.put("email", email);
		}
		return oauth2Login()
			.clientRegistration(CommonOAuth2Provider.GITHUB.getBuilder("github")
				.clientId("test-client-id")
				.clientSecret("test-client-secret")
				.build())
			.oauth2User(new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("OAUTH2_USER")), attributes, "id"));
	}

	/** An open early-career software internship in Cluj-Napoca, first seen at {@code seenAt}, not yet saved. */
	public static Posting internship(CompanySource source, String externalId, String title, Instant postedAt,
			Instant seenAt) {
		Posting posting = new Posting(source, externalId, title, "https://example.com/" + externalId,
				List.of("Cluj-Napoca"), RemoteType.HYBRID, "Join us.", postedAt, "hash-" + externalId, seenAt);
		posting.applyClassification(new Classification(true, OpportunityType.INTERNSHIP, Domain.SOFTWARE, Seniority.INTERN,
				true, "en", null, List.of()));
		posting.applySkills(List.of("Java"));
		return posting;
	}

}
