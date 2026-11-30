package dev.init.account;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import dev.init.classification.SkillExtractor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Accounts behind signed-in sessions, and their profiles. */
@Service
public class AccountService {

	private final UserAccountRepository users;

	private final SkillExtractor skills;

	public AccountService(UserAccountRepository users, SkillExtractor skills) {
		this.users = users;
		this.skills = skills;
	}

	/**
	 * The account of a signed-in user, created on their first request. The provider's user id is
	 * the principal name: GitHub's numeric {@code id}, Google's {@code sub}.
	 */
	@Transactional
	public Optional<UserAccount> current(OAuth2AuthenticationToken authentication) {
		Optional<AuthProvider> provider = AuthProvider
			.fromRegistrationId(authentication.getAuthorizedClientRegistrationId());
		if (provider.isEmpty()) {
			return Optional.empty();
		}
		String providerUserId = authentication.getName();
		return Optional.of(users.findByProviderAndProviderUserId(provider.get(), providerUserId)
			.orElseGet(() -> users.save(new UserAccount(provider.get(), providerUserId,
					displayName(authentication.getPrincipal()), text(authentication.getPrincipal(), "email")))));
	}

	/**
	 * The signed-in user's account, for endpoints under {@code /api/me}.
	 *
	 * @throws ResponseStatusException 401 without a usable session
	 */
	@Transactional
	public UserAccount signedIn(OAuth2AuthenticationToken authentication) {
		if (authentication == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}
		return current(authentication).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
	}

	/**
	 * @throws IllegalArgumentException if a skill is not in the vocabulary
	 */
	@Transactional
	public UserAccount updateProfile(UserAccount user, ProfileRequest request) {
		Set<String> known = Set.copyOf(skills.vocabulary());
		List<String> unknown = request.skills().stream().filter(skill -> !known.contains(skill)).toList();
		if (!unknown.isEmpty()) {
			throw new IllegalArgumentException("Unknown skills: " + String.join(", ", unknown));
		}
		UserAccount managed = users.findById(user.getId()).orElseThrow();
		managed.updateProfile(trimToNull(request.fieldOfStudy()), request.studyYear(), distinct(request.skills()),
				distinct(request.cities().stream().map(String::strip).toList()));
		return managed;
	}

	/**
	 * @throws IllegalArgumentException for a language Init is not written in
	 */
	@Transactional
	public UserAccount changeLanguage(UserAccount user, String language) {
		UserAccount managed = users.findById(user.getId()).orElseThrow();
		managed.changeLanguage(language);
		return managed;
	}

	@Transactional
	public void delete(UserAccount user) {
		users.deleteById(user.getId());
	}

	private static String displayName(OAuth2User principal) {
		String name = text(principal, "name");
		return name != null ? name : text(principal, "login");
	}

	private static String text(OAuth2User principal, String attribute) {
		Object value = principal.getAttribute(attribute);
		return value == null ? null : trimToNull(value.toString());
	}

	private static String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.strip();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private static List<String> distinct(List<String> values) {
		return List.copyOf(new LinkedHashSet<>(values));
	}

}
