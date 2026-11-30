package dev.init.match;

import java.util.List;

/**
 * How well one posting fits one profile, and why.
 *
 * @param score 0-100, or null when the profile says nothing that can be compared with this posting
 * @param matchedSkills skills the posting mentions and the profile has
 * @param missingSkills skills the posting mentions and the profile does not have
 * @param reasons one per part of the score, most important first; the page turns them into sentences
 */
public record MatchScore(long postingId, Integer score, List<String> matchedSkills, List<String> missingSkills,
		List<MatchReason> reasons) {

	public MatchScore {
		matchedSkills = List.copyOf(matchedSkills);
		missingSkills = List.copyOf(missingSkills);
		reasons = List.copyOf(reasons);
	}

}
