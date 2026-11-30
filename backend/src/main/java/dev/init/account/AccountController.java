package dev.init.account;

import java.util.List;

import dev.init.classification.SkillExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Who is signed in, their profile, and deleting the account. */
@RestController
@RequestMapping("/api")
class AccountController {

	private final AccountService accounts;

	private final AuthProperties auth;

	private final SkillExtractor skills;

	AccountController(AccountService accounts, AuthProperties auth, SkillExtractor skills) {
		this.accounts = accounts;
		this.auth = auth;
		this.skills = skills;
	}

	/** Providers a user can sign in with; the frontend shows one button each. Public. */
	@GetMapping("/auth/providers")
	List<String> providers() {
		return auth.providers();
	}

	/** Skills a profile can list. Public. */
	@GetMapping("/skills")
	List<String> skills() {
		return skills.vocabulary();
	}

	/**
	 * The signed-in user. Reading the CSRF token here makes Spring Security send its cookie, which
	 * the frontend needs before its first change.
	 */
	@GetMapping("/me")
	MeResponse me(OAuth2AuthenticationToken authentication, CsrfToken csrfToken) {
		csrfToken.getToken();
		return MeResponse.of(user(authentication));
	}

	@PutMapping("/me/profile")
	MeResponse updateProfile(OAuth2AuthenticationToken authentication, @Valid @RequestBody ProfileRequest request) {
		return MeResponse.of(accounts.updateProfile(user(authentication), request));
	}

	/** The language the user reads Init in, so their alert emails use it too. */
	@PutMapping("/me/language")
	MeResponse changeLanguage(OAuth2AuthenticationToken authentication, @Valid @RequestBody LanguageRequest request) {
		return MeResponse.of(accounts.changeLanguage(user(authentication), request.language()));
	}

	record LanguageRequest(@NotNull @Pattern(regexp = "en|ro") String language) {
	}

	/** Deletes the account and everything stored for it, then ends the session. */
	@DeleteMapping("/me")
	ResponseEntity<Void> delete(OAuth2AuthenticationToken authentication, HttpServletRequest request) {
		accounts.delete(user(authentication));
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		SecurityContextHolder.clearContext();
		return ResponseEntity.noContent().build();
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail invalid(IllegalArgumentException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	private UserAccount user(OAuth2AuthenticationToken authentication) {
		if (authentication == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}
		return accounts.current(authentication)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
	}

}
