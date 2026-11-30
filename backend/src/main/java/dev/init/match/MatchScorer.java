package dev.init.match;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.init.classification.Domain;
import dev.init.match.MatchReason.Code;
import dev.init.posting.PostingResponse;
import dev.init.source.RemoteType;
import org.springframework.stereotype.Component;

/**
 * Scores how well a posting fits a profile, out of 100, and says why. An explainable heuristic, not a
 * learned model (docs/adr/0009-explainable-match-score.md). Four parts, with these weights:
 * <ul>
 * <li><b>Skills, 50:</b> the share of the posting's skills the profile has.</li>
 * <li><b>Place, 25:</b> remote, or in one of the preferred cities.</li>
 * <li><b>Stage, 15:</b> internships and working-student roles suit students; junior and graduate roles
 * suit final-year students and graduates.</li>
 * <li><b>Field, 10:</b> the posting's domain is one the field of study usually leads to.</li>
 * </ul>
 * Only the parts that can be judged count: the profile has to say something about them (skills, cities,
 * year, a recognised field), and the skills part also needs a posting that names skills. The score is the
 * share of the points of those parts, so "80%" with only skills filled in means "you have 80% of the skills
 * asked for". With nothing to judge there is no score at all, rather than a number that pretends to know.
 * The reasons are codes with values ({@link MatchReason}); the frontend writes them in the reader's language.
 */
@Component
public class MatchScorer {

	static final int SKILLS = 50;

	static final int PLACE = 25;

	static final int STAGE = 15;

	static final int FIELD = 10;

	/** From this year of study on, junior and graduate roles are a full fit. */
	static final int FINAL_YEARS_FROM = 3;

	public MatchScore score(MatchProfile profile, PostingResponse posting) {
		Tally tally = new Tally();
		List<String> matched = new ArrayList<>();
		List<String> missing = new ArrayList<>();
		skills(profile, posting, matched, missing, tally);
		place(profile, posting, tally);
		stage(profile, posting, tally);
		field(profile, posting, tally);
		return new MatchScore(posting.id(), tally.score(), matched, missing, tally.reasons);
	}

	/** The points earned, the points of the parts that could be judged, and the reasons. */
	private static final class Tally {

		private final List<MatchReason> reasons = new ArrayList<>();

		private double earned;

		private int possible;

		void judge(int weight, double points) {
			possible += weight;
			earned += points;
		}

		/** Out of 100, or null when no part could be judged. */
		Integer score() {
			return possible == 0 ? null : Math.clamp(Math.round(100 * earned / possible), 0, 100);
		}

	}

	private static void skills(MatchProfile profile, PostingResponse posting, List<String> matched,
			List<String> missing, Tally tally) {
		if (profile.skills().isEmpty()) {
			return;
		}
		if (posting.skills().isEmpty()) {
			tally.reasons.add(MatchReason.of(Code.NO_SKILLS_LISTED));
			return;
		}
		Set<String> mine = Set.copyOf(profile.skills());
		for (String skill : posting.skills()) {
			(mine.contains(skill) ? matched : missing).add(skill);
		}
		if (!matched.isEmpty()) {
			tally.reasons.add(new MatchReason(Code.SKILLS_HAVE, matched));
		}
		if (!missing.isEmpty()) {
			tally.reasons.add(new MatchReason(Code.SKILLS_MISSING, missing));
		}
		tally.judge(SKILLS, (double) SKILLS * matched.size() / posting.skills().size());
	}

	private static void place(MatchProfile profile, PostingResponse posting, Tally tally) {
		if (profile.cities().isEmpty()) {
			return;
		}
		if (posting.remoteType() == RemoteType.REMOTE) {
			tally.reasons.add(MatchReason.of(Code.REMOTE));
			tally.judge(PLACE, PLACE);
			return;
		}
		for (String location : posting.locations()) {
			Set<String> place = placeWords(location);
			for (String city : profile.cities()) {
				if (placeWords(city).stream().anyMatch(place::contains)) {
					tally.reasons.add(MatchReason.of(Code.IN_YOUR_CITY, location));
					tally.judge(PLACE, PLACE);
					return;
				}
			}
		}
		tally.reasons.add(MatchReason.of(Code.NOT_IN_YOUR_CITIES));
		tally.judge(PLACE, 0);
	}

	/**
	 * The words of a place name that identify it: "Cluj-Napoca" and "Cluj, Jucu" share "cluj". Short
	 * words ("de", "ro") are left out, and Bucharest has two spellings.
	 */
	static Set<String> placeWords(String place) {
		Set<String> words = new HashSet<>();
		for (String word : FieldOfStudyDomains.normalize(place).split(" ")) {
			// "romania" is in most locations, so it would make every city match every other
			if (word.length() >= 3 && !word.equals("romania")) {
				words.add(word.equals("bucharest") ? "bucuresti" : word);
			}
		}
		return words;
	}

	private static void stage(MatchProfile profile, PostingResponse posting, Tally tally) {
		Integer year = profile.studyYear();
		if (year == null) {
			return;
		}
		switch (posting.opportunityType()) {
			case INTERNSHIP, WORKING_STUDENT -> {
				tally.reasons.add(MatchReason.of(Code.FOR_STUDENTS, String.valueOf(year)));
				tally.judge(STAGE, STAGE);
			}
			case GRADUATE_PROGRAM, JUNIOR -> {
				if (year < FINAL_YEARS_FROM) {
					tally.reasons.add(MatchReason.of(Code.FOR_FINAL_YEARS));
					tally.judge(STAGE, STAGE / 3);
				}
				else {
					tally.reasons.add(MatchReason.of(Code.JUNIOR_OR_GRADUATE));
					tally.judge(STAGE, STAGE);
				}
			}
			case OTHER -> {
				tally.reasons.add(MatchReason.of(Code.NOT_EARLY_CAREER));
				tally.judge(STAGE, 0);
			}
		}
	}

	private static void field(MatchProfile profile, PostingResponse posting, Tally tally) {
		Set<Domain> domains = FieldOfStudyDomains.of(profile.fieldOfStudy());
		if (domains.isEmpty()) {
			return;
		}
		if (domains.contains(posting.domain())) {
			tally.reasons.add(MatchReason.of(Code.FITS_FIELD, profile.fieldOfStudy().strip()));
			tally.judge(FIELD, FIELD);
		}
		else {
			tally.judge(FIELD, 0);
		}
	}

}
