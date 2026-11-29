package dev.init.account;

import java.util.Locale;
import java.util.Optional;

/** Where a user signs in. The name in lower case is the OAuth2 registration id ({@code github}). */
public enum AuthProvider {

	GITHUB, GOOGLE;

	public String registrationId() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Optional<AuthProvider> fromRegistrationId(String registrationId) {
		for (AuthProvider provider : values()) {
			if (provider.registrationId().equals(registrationId)) {
				return Optional.of(provider);
			}
		}
		return Optional.empty();
	}

}
