package dev.init.match;

import java.util.List;

/**
 * How well one posting fits one profile, and why.
 *
 * @param score 0-100
 * @param matchedSkills skills the posting mentions and the profile has
 * @param missingSkills skills the posting mentions and the profile does not have
 * @param reasons one short sentence per part of the score, most important first
 */
public record MatchScore(long postingId, int score, List<String> matchedSkills, List<String> missingSkills,
		List<String> reasons) {

	public MatchScore {
		matchedSkills = List.copyOf(matchedSkills);
		missingSkills = List.copyOf(missingSkills);
		reasons = List.copyOf(reasons);
	}

}
