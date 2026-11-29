package dev.init.match;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import dev.init.classification.Domain;
import dev.init.posting.PostingResponse;
import dev.init.source.RemoteType;
import org.springframework.stereotype.Component;

/**
 * Scores how well a posting fits a profile, out of 100, and says why. An explainable heuristic, not a
 * learned model (docs/adr/0009-explainable-match-score.md):
 * <ul>
 * <li><b>Skills, 50:</b> the share of the posting's skills the profile has.</li>
 * <li><b>Place, 25:</b> remote, or in one of the preferred cities.</li>
 * <li><b>Stage, 15:</b> internships and working-student roles suit students; junior and graduate roles
 * suit final-year students and graduates.</li>
 * <li><b>Field, 10:</b> the posting's domain is one the field of study usually leads to.</li>
 * </ul>
 * A part the profile says nothing about counts half, so an empty profile gives about 50 everywhere
 * instead of 0, and filling in the profile moves the score both ways.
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
		List<String> reasons = new ArrayList<>();
		List<String> matched = new ArrayList<>();
		List<String> missing = new ArrayList<>();
		int score = skills(profile, posting, matched, missing, reasons) + place(profile, posting, reasons)
				+ stage(profile, posting, reasons) + field(profile, posting, reasons);
		return new MatchScore(posting.id(), Math.clamp(score, 0, 100), matched, missing, reasons);
	}

	private static int skills(MatchProfile profile, PostingResponse posting, List<String> matched,
			List<String> missing, List<String> reasons) {
		if (posting.skills().isEmpty()) {
			reasons.add("The posting names no specific skills");
			return SKILLS / 2;
		}
		Set<String> mine = Set.copyOf(profile.skills());
		for (String skill : posting.skills()) {
			(mine.contains(skill) ? matched : missing).add(skill);
		}
		if (!matched.isEmpty()) {
			reasons.add("You have " + join(matched));
		}
		if (!missing.isEmpty()) {
			reasons.add("Missing " + join(missing));
		}
		return Math.round((float) SKILLS * matched.size() / posting.skills().size());
	}

	private static int place(MatchProfile profile, PostingResponse posting, List<String> reasons) {
		if (posting.remoteType() == RemoteType.REMOTE) {
			reasons.add("Remote");
			return PLACE;
		}
		if (profile.cities().isEmpty()) {
			return PLACE / 2;
		}
		for (String location : posting.locations()) {
			Set<String> place = placeWords(location);
			for (String city : profile.cities()) {
				if (placeWords(city).stream().anyMatch(place::contains)) {
					reasons.add("In " + location + ", one of your cities");
					return PLACE;
				}
			}
		}
		reasons.add("Not in your preferred cities");
		return 0;
	}

	/**
	 * The words of a place name that identify it: "Cluj-Napoca" and "Cluj, Jucu" share "cluj". Short
	 * words ("de", "ro") are left out, and Bucharest has two spellings.
	 */
	static Set<String> placeWords(String place) {
		Set<String> words = new java.util.HashSet<>();
		for (String word : FieldOfStudyDomains.normalize(place).split(" ")) {
			// "romania" is in most locations, so it would make every city match every other
			if (word.length() >= 3 && !word.equals("romania")) {
				words.add(word.equals("bucharest") ? "bucuresti" : word);
			}
		}
		return words;
	}

	private static int stage(MatchProfile profile, PostingResponse posting, List<String> reasons) {
		Integer year = profile.studyYear();
		return switch (posting.opportunityType()) {
			case INTERNSHIP, WORKING_STUDENT -> {
				if (year == null) {
					yield STAGE / 2;
				}
				reasons.add("Made for students like you (year " + year + ")");
				yield STAGE;
			}
			case GRADUATE_PROGRAM, JUNIOR -> {
				if (year != null && year < FINAL_YEARS_FROM) {
					reasons.add("Usually for final-year students and graduates");
					yield STAGE / 3;
				}
				reasons.add("A junior or graduate role");
				yield STAGE;
			}
			case OTHER -> {
				reasons.add("Not marked as an early-career role");
				yield 0;
			}
		};
	}

	private static int field(MatchProfile profile, PostingResponse posting, List<String> reasons) {
		Set<Domain> domains = FieldOfStudyDomains.of(profile.fieldOfStudy());
		if (domains.isEmpty()) {
			return FIELD / 2;
		}
		if (domains.contains(posting.domain())) {
			reasons.add("Fits your field (" + profile.fieldOfStudy().strip() + ")");
			return FIELD;
		}
		return 0;
	}

	private static String join(List<String> items) {
		if (items.size() == 1) {
			return items.getFirst();
		}
		return String.join(", ", items.subList(0, items.size() - 1)) + " and " + items.getLast();
	}

}
