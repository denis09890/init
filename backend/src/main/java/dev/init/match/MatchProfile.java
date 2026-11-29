package dev.init.match;

import java.util.List;

import dev.init.account.UserAccount;

/** The parts of a user's profile the match score reads. Every field may be empty. */
public record MatchProfile(String fieldOfStudy, Integer studyYear, List<String> skills, List<String> cities) {

	public MatchProfile {
		skills = skills == null ? List.of() : List.copyOf(skills);
		cities = cities == null ? List.of() : List.copyOf(cities);
	}

	public static MatchProfile of(UserAccount user) {
		return new MatchProfile(user.getFieldOfStudy(), user.getStudyYear(), user.getSkills(), user.getCities());
	}

}
