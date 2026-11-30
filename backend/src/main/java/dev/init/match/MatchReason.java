package dev.init.match;

import java.util.List;

/**
 * One part of a match score's explanation, as a code with its values rather than a sentence, so the
 * page can say it in the reader's language: {@code SKILLS_HAVE ["Java", "SQL"]} becomes "You have Java and
 * SQL" or "Ai Java și SQL".
 *
 * @param values what the sentence names: skills, a location, a year of study or a field; empty when it names nothing
 */
public record MatchReason(Code code, List<String> values) {

	public MatchReason {
		values = List.copyOf(values);
	}

	static MatchReason of(Code code, String... values) {
		return new MatchReason(code, List.of(values));
	}

	public enum Code {

		/** The profile has these skills the posting asks for. */
		SKILLS_HAVE,

		/** The posting asks for these skills, the profile does not have them. */
		SKILLS_MISSING,

		/** The posting names none of the skills Init knows. */
		NO_SKILLS_LISTED,

		REMOTE,

		/** The posting is in this location, one of the profile's cities. */
		IN_YOUR_CITY,

		NOT_IN_YOUR_CITIES,

		/** An internship or working-student role for a student in this year. */
		FOR_STUDENTS,

		/** A junior or graduate role, while the profile is in its first years of study. */
		FOR_FINAL_YEARS,

		/** A junior or graduate role that suits the profile. */
		JUNIOR_OR_GRADUATE,

		NOT_EARLY_CAREER,

		/** The posting's domain is one this field of study usually leads to. */
		FITS_FIELD

	}

}
