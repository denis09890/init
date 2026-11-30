package dev.init.account;

import java.util.List;

/**
 * The signed-in user and their profile, as {@code GET /api/me} returns it. Never includes the
 * provider's tokens.
 *
 * @param language {@code en} or {@code ro}: the language their alert emails are written in
 */
public record MeResponse(String provider, String displayName, String email, String language, Profile profile) {

	public record Profile(String fieldOfStudy, Integer studyYear, List<String> skills, List<String> cities) {
	}

	static MeResponse of(UserAccount user) {
		return new MeResponse(user.getProvider().registrationId(), user.getDisplayName(), user.getEmail(),
				user.getLanguage(),
				new Profile(user.getFieldOfStudy(), user.getStudyYear(), user.getSkills(), user.getCities()));
	}

}
