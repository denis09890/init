package dev.init.account;

import java.util.List;

/**
 * The signed-in user and their profile, as {@code GET /api/me} returns it. Never includes the
 * provider's tokens.
 */
public record MeResponse(String provider, String displayName, String email, Profile profile) {

	public record Profile(String fieldOfStudy, Integer studyYear, List<String> skills, List<String> cities) {
	}

	static MeResponse of(UserAccount user) {
		return new MeResponse(user.getProvider().registrationId(), user.getDisplayName(), user.getEmail(),
				new Profile(user.getFieldOfStudy(), user.getStudyYear(), user.getSkills(), user.getCities()));
	}

}
