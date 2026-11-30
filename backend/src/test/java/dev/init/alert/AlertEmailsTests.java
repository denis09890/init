package dev.init.alert;

import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import dev.init.classification.Domain;
import dev.init.classification.OpportunityType;
import dev.init.classification.Seniority;
import dev.init.posting.PostingResponse;
import dev.init.posting.PostingResponse.CompanyRef;
import dev.init.posting.PostingStatus;
import dev.init.source.RemoteType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AlertEmailsTests {

	private static final String BASE = "https://init.example";

	@Test
	void listsEachSearchWithLinksToInitAndAWayToSwitchOff() {
		AlertEmails.Email email = AlertEmails.of(List.of(
				new AlertEmails.Section("Java <Cluj>", List.of(posting(1, "Java Intern"), posting(2, "SQL Intern")))), BASE, "en");

		assertThat(email.subject()).isEqualTo("2 new postings for your saved searches on Init");
		assertThat(email.html()).contains("Java &lt;Cluj&gt;")
			.contains("<a href=\"https://init.example/postings/1\">Java Intern</a>")
			.contains("Acme &middot; Cluj-Napoca")
			.contains("https://init.example/searches")
			.doesNotContain("more on");
	}

	@Test
	void oneNewPostingIsSingular() {
		assertThat(AlertEmails.of(List.of(new AlertEmails.Section("A", List.of(posting(1, "X")))), BASE, "en").subject())
			.isEqualTo("1 new posting for your saved searches on Init");
	}

	@Test
	void speaksRomanianWithItsPlurals() {
		AlertEmails.Email email = AlertEmails.of(List.of(new AlertEmails.Section("Java", List.of(posting(1, "Java Intern"),
				posting(2, "SQL Intern")))), BASE, "ro");

		assertThat(email.subject()).isEqualTo("2 anunțuri noi pentru căutările tale salvate pe Init");
		assertThat(email.html()).contains("Anunțuri noi pentru început de carieră").contains("Gestionează sau oprește alertele");
		assertThat(AlertEmails.of(List.of(new AlertEmails.Section("A", List.of(posting(1, "X")))), BASE, "ro").subject())
			.startsWith("1 anunț nou");
		List<PostingResponse> many = IntStream.rangeClosed(1, 25).mapToObj(i -> posting(i, "Intern " + i)).toList();
		assertThat(AlertEmails.of(List.of(new AlertEmails.Section("All", many)), BASE, "ro").subject())
			.startsWith("25 de anunțuri noi");
	}

	@Test
	void showsAtMostThirtyPostingsAndCountsTheRest() {
		List<PostingResponse> many = IntStream.rangeClosed(1, 40).mapToObj(i -> posting(i, "Intern " + i)).toList();

		AlertEmails.Email email = AlertEmails.of(List.of(new AlertEmails.Section("All", many)), BASE, "en");

		assertThat(email.subject()).startsWith("40 new postings");
		assertThat(email.html()).contains("/postings/30\"").doesNotContain("/postings/31\"").contains("And 10 more on");
		assertThat(email.html().length()).isLessThanOrEqualTo(OutboxEmail.BODY_MAX_LENGTH);
	}

	@Test
	void staysWithinTheOutboxColumnEvenWithVeryLongNames() {
		List<PostingResponse> many = IntStream.rangeClosed(1, 30)
			.mapToObj(i -> posting(i, "T".repeat(500), "C".repeat(500), List.of("L".repeat(400))))
			.toList();

		assertThat(AlertEmails.of(List.of(new AlertEmails.Section("All", many)), BASE, "en").html().length())
			.isLessThanOrEqualTo(OutboxEmail.BODY_MAX_LENGTH);
	}

	private static PostingResponse posting(long id, String title) {
		return posting(id, title, "Acme", List.of("Cluj-Napoca"));
	}

	private static PostingResponse posting(long id, String title, String company, List<String> locations) {
		Instant seen = Instant.parse("2026-11-20T10:00:00Z");
		return new PostingResponse(id, title, new CompanyRef(company, "acme"), "https://example.com/" + id, locations,
				RemoteType.HYBRID, null, seen, seen, seen, null, PostingStatus.OPEN, true, true,
				OpportunityType.INTERNSHIP, Domain.SOFTWARE, Seniority.INTERN, "en", null, List.of());
	}

}
