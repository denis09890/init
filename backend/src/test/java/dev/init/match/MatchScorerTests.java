package dev.init.match;

import java.time.Instant;
import java.util.List;

import dev.init.classification.Domain;
import dev.init.classification.OpportunityType;
import dev.init.classification.Seniority;
import dev.init.posting.PostingResponse;
import dev.init.posting.PostingStatus;
import dev.init.source.RemoteType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MatchScorerTests {

	private final MatchScorer scorer = new MatchScorer();

	private static final MatchProfile STUDENT = new MatchProfile("Computer Science", 3, List.of("Java", "SQL", "English"),
			List.of("Cluj-Napoca"));

	@Test
	void aPerfectFitScores100AndSaysWhy() {
		MatchScore match = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE, RemoteType.HYBRID,
				List.of("Cluj-Napoca"), List.of("Java", "SQL")));

		assertThat(match.score()).isEqualTo(100);
		assertThat(match.matchedSkills()).containsExactly("Java", "SQL");
		assertThat(match.missingSkills()).isEmpty();
		assertThat(match.reasons()).containsExactly("You have Java and SQL", "In Cluj-Napoca, one of your cities",
				"Made for students like you (year 3)", "Fits your field (Computer Science)");
	}

	@Test
	void missingSkillsLowerTheScoreInProportion() {
		MatchScore match = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE, RemoteType.HYBRID,
				List.of("Cluj-Napoca"), List.of("Java", "Docker", "Kubernetes", "AWS")));

		assertThat(match.score()).as("1 of 4 skills: 13 + 25 + 15 + 10").isEqualTo(63);
		assertThat(match.missingSkills()).containsExactly("Docker", "Kubernetes", "AWS");
		assertThat(match.reasons()).contains("You have Java", "Missing Docker, Kubernetes and AWS");
	}

	@Test
	void placeCountsForRemoteRolesAndForCitiesWrittenDifferently() {
		assertThat(scorer.score(STUDENT, posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.REMOTE,
				List.of("Romania"), List.of())).reasons()).contains("Remote");
		assertThat(scorer.score(STUDENT, posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.ONSITE,
				List.of("Cluj, Jucu"), List.of())).reasons()).contains("In Cluj, Jucu, one of your cities");
		MatchProfile bucharest = new MatchProfile(null, null, List.of(), List.of("București"));
		assertThat(scorer.score(bucharest, posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.ONSITE,
				List.of("Bucharest, Romania"), List.of())).reasons()).contains("In Bucharest, Romania, one of your cities");
	}

	@Test
	void anotherCityInRomaniaIsNotAMatch() {
		MatchScore match = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE, RemoteType.ONSITE,
				List.of("Iasi, Romania"), List.of("Java")));

		assertThat(match.reasons()).contains("Not in your preferred cities");
		assertThat(match.score()).as("50 + 0 + 15 + 10").isEqualTo(75);
	}

	@Test
	void juniorRolesSuitFinalYearsBetterThanFirstYears() {
		PostingResponse junior = posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.REMOTE, List.of(),
				List.of());
		MatchProfile firstYear = new MatchProfile("Computer Science", 1, List.of(), List.of());
		MatchProfile finalYear = new MatchProfile("Computer Science", 4, List.of(), List.of());

		assertThat(scorer.score(firstYear, junior).score()).isLessThan(scorer.score(finalYear, junior).score());
		assertThat(scorer.score(firstYear, junior).reasons()).contains("Usually for final-year students and graduates");
	}

	@Test
	void anEmptyProfileGivesAMiddleScoreWithoutPretendingToKnow() {
		MatchScore match = scorer.score(new MatchProfile(null, null, List.of(), List.of()),
				posting(OpportunityType.INTERNSHIP, Domain.FINANCE, RemoteType.HYBRID, List.of("Cluj-Napoca"),
						List.of()));

		assertThat(match.score()).as("25 + 12 + 7 + 5").isEqualTo(49);
		assertThat(match.reasons()).containsExactly("The posting names no specific skills");
	}

	@Test
	void aRoleOutsideTheFieldGetsNoFieldPoints() {
		MatchScore inField = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE,
				RemoteType.REMOTE, List.of(), List.of()));
		MatchScore outside = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.LEGAL,
				RemoteType.REMOTE, List.of(), List.of()));

		assertThat(inField.score() - outside.score()).isEqualTo(MatchScorer.FIELD);
	}

	@Test
	void aPostingThatIsNotEarlyCareerSaysSo() {
		assertThat(scorer.score(STUDENT, posting(OpportunityType.OTHER, Domain.SOFTWARE, RemoteType.REMOTE, List.of(),
				List.of())).reasons()).contains("Not marked as an early-career role");
	}

	private static PostingResponse posting(OpportunityType type, Domain domain, RemoteType remote,
			List<String> locations, List<String> skills) {
		return new PostingResponse(1L, "Title", new PostingResponse.CompanyRef("Acme", "acme"), "https://example.com/1",
				locations, remote, null, null, Instant.EPOCH, Instant.EPOCH, null, PostingStatus.OPEN,
				type != OpportunityType.OTHER, true, type, domain, Seniority.UNKNOWN, "en", null, skills);
	}

}
