package dev.init.account;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;

/**
 * OAuth2 credentials of the login providers, from environment variables ({@code GITHUB_CLIENT_ID},
 * ...). A provider without both values is left out, so the application starts, and the public site
 * works, before any credentials exist; the frontend then shows no sign-in button for it.
 */
@ConfigurationProperties(prefix = "init.auth")
public record AuthProperties(@DefaultValue Provider github, @DefaultValue Provider google) {

	public record Provider(String clientId, String clientSecret) {

		boolean isConfigured() {
			return clientId != null && !clientId.isBlank() && clientSecret != null && !clientSecret.isBlank();
		}

	}

	/** Spring Security's defaults for GitHub and Google (endpoints, scopes), with our credentials. */
	List<ClientRegistration> registrations() {
		List<ClientRegistration> registrations = new ArrayList<>();
		if (github.isConfigured()) {
			registrations.add(CommonOAuth2Provider.GITHUB.getBuilder(AuthProvider.GITHUB.registrationId())
				.clientId(github.clientId())
				.clientSecret(github.clientSecret())
				.build());
		}
		if (google.isConfigured()) {
			registrations.add(CommonOAuth2Provider.GOOGLE.getBuilder(AuthProvider.GOOGLE.registrationId())
				.clientId(google.clientId())
				.clientSecret(google.clientSecret())
				.build());
		}
		return registrations;
	}

	/** Registration ids a user can sign in with, e.g. {@code ["github", "google"]}. */
	public List<String> providers() {
		return registrations().stream().map(ClientRegistration::getRegistrationId).toList();
	}

}
