package dev.init.match;

import java.time.Instant;
import java.util.List;

import dev.init.classification.Domain;
import dev.init.classification.OpportunityType;
import dev.init.classification.Seniority;
import dev.init.match.MatchReason.Code;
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
		assertThat(match.reasons()).containsExactly(new MatchReason(Code.SKILLS_HAVE, List.of("Java", "SQL")),
				MatchReason.of(Code.IN_YOUR_CITY, "Cluj-Napoca"), MatchReason.of(Code.FOR_STUDENTS, "3"),
				MatchReason.of(Code.FITS_FIELD, "Computer Science"));
	}

	@Test
	void missingSkillsLowerTheScoreInProportion() {
		MatchScore match = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE, RemoteType.HYBRID,
				List.of("Cluj-Napoca"), List.of("Java", "Docker", "Kubernetes", "AWS")));

		assertThat(match.score()).as("1 of 4 skills: 13 + 25 + 15 + 10").isEqualTo(63);
		assertThat(match.missingSkills()).containsExactly("Docker", "Kubernetes", "AWS");
		assertThat(match.reasons()).contains(MatchReason.of(Code.SKILLS_HAVE, "Java"),
				new MatchReason(Code.SKILLS_MISSING, List.of("Docker", "Kubernetes", "AWS")));
	}

	@Test
	void placeCountsForRemoteRolesAndForCitiesWrittenDifferently() {
		assertThat(scorer.score(STUDENT, posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.REMOTE,
				List.of("Romania"), List.of())).reasons()).contains(MatchReason.of(Code.REMOTE));
		assertThat(scorer.score(STUDENT, posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.ONSITE,
				List.of("Cluj, Jucu"), List.of())).reasons()).contains(MatchReason.of(Code.IN_YOUR_CITY, "Cluj, Jucu"));
		MatchProfile bucharest = new MatchProfile(null, null, List.of(), List.of("București"));
		assertThat(scorer.score(bucharest, posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.ONSITE,
				List.of("Bucharest, Romania"), List.of())).reasons())
			.contains(MatchReason.of(Code.IN_YOUR_CITY, "Bucharest, Romania"));
	}

	@Test
	void anotherCityInRomaniaIsNotAMatch() {
		MatchScore match = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE, RemoteType.ONSITE,
				List.of("Iasi, Romania"), List.of("Java")));

		assertThat(match.reasons()).contains(MatchReason.of(Code.NOT_IN_YOUR_CITIES));
		assertThat(match.score()).as("50 + 0 + 15 + 10").isEqualTo(75);
	}

	@Test
	void juniorRolesSuitFinalYearsBetterThanFirstYears() {
		PostingResponse junior = posting(OpportunityType.JUNIOR, Domain.SOFTWARE, RemoteType.REMOTE, List.of(),
				List.of());
		MatchProfile firstYear = new MatchProfile("Computer Science", 1, List.of(), List.of());
		MatchProfile finalYear = new MatchProfile("Computer Science", 4, List.of(), List.of());

		assertThat(scorer.score(firstYear, junior).score()).isLessThan(scorer.score(finalYear, junior).score());
		assertThat(scorer.score(firstYear, junior).reasons()).contains(MatchReason.of(Code.FOR_FINAL_YEARS));
	}

	@Test
	void anEmptyProfileGetsNoScoreInsteadOfPretendingToKnow() {
		MatchScore match = scorer.score(new MatchProfile(null, null, List.of(), List.of()),
				posting(OpportunityType.INTERNSHIP, Domain.FINANCE, RemoteType.REMOTE, List.of("Cluj-Napoca"),
						List.of("Excel")));

		assertThat(match.score()).isNull();
		assertThat(match.reasons()).isEmpty();
	}

	@Test
	void onlyThePartsTheProfileFilledInCount() {
		MatchProfile skillsOnly = new MatchProfile(null, null, List.of("Java", "SQL", "Docker", "AWS"), List.of());

		MatchScore match = scorer.score(skillsOnly, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE,
				RemoteType.ONSITE, List.of("Iasi"), List.of("Java", "SQL", "Docker", "AWS", "Kubernetes")));

		assertThat(match.score()).as("4 of 5 skills, nothing else to judge").isEqualTo(80);
	}

	@Test
	void aPostingWithoutSkillsIsJudgedOnTheRest() {
		MatchScore match = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE,
				RemoteType.ONSITE, List.of("Cluj-Napoca"), List.of()));

		assertThat(match.score()).as("place, stage and field all fit").isEqualTo(100);
		assertThat(match.reasons()).first().isEqualTo(MatchReason.of(Code.NO_SKILLS_LISTED));
	}

	@Test
	void aRoleOutsideTheFieldGetsNoFieldPoints() {
		MatchScore inField = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.SOFTWARE,
				RemoteType.REMOTE, List.of(), List.of()));
		MatchScore outside = scorer.score(STUDENT, posting(OpportunityType.INTERNSHIP, Domain.LEGAL,
				RemoteType.REMOTE, List.of(), List.of()));

		assertThat(inField.score()).isEqualTo(100);
		assertThat(outside.score()).as("40 of 50: place and stage, no field").isEqualTo(80);
	}

	@Test
	void aPostingThatIsNotEarlyCareerSaysSo() {
		assertThat(scorer.score(STUDENT, posting(OpportunityType.OTHER, Domain.SOFTWARE, RemoteType.REMOTE, List.of(),
				List.of())).reasons()).contains(MatchReason.of(Code.NOT_EARLY_CAREER));
	}

	private static PostingResponse posting(OpportunityType type, Domain domain, RemoteType remote,
			List<String> locations, List<String> skills) {
		return new PostingResponse(1L, "Title", new PostingResponse.CompanyRef("Acme", "acme"), "https://example.com/1",
				locations, remote, null, null, Instant.EPOCH, Instant.EPOCH, null, PostingStatus.OPEN,
				type != OpportunityType.OTHER, true, type, domain, Seniority.UNKNOWN, "en", null, skills);
	}

}
