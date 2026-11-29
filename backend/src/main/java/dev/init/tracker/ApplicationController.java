package dev.init.tracker;

import java.util.List;

import dev.init.account.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The signed-in user's application tracker. */
@RestController
@RequestMapping("/api/me/applications")
class ApplicationController {

	private final AccountService accounts;

	private final ApplicationService applications;

	ApplicationController(AccountService accounts, ApplicationService applications) {
		this.accounts = accounts;
		this.applications = applications;
	}

	@GetMapping
	List<ApplicationResponse> list(OAuth2AuthenticationToken authentication) {
		return applications.list(accounts.signedIn(authentication));
	}

	/** Tracks the posting with the given status and note; the same call changes them later. */
	@PutMapping("/{postingId}")
	ApplicationResponse save(OAuth2AuthenticationToken authentication, @PathVariable long postingId,
			@Valid @RequestBody ApplicationRequest request) {
		return applications.save(accounts.signedIn(authentication), postingId, request);
	}

	@DeleteMapping("/{postingId}")
	ResponseEntity<Void> delete(OAuth2AuthenticationToken authentication, @PathVariable long postingId) {
		return applications.delete(accounts.signedIn(authentication), postingId) ? ResponseEntity.noContent().build()
				: ResponseEntity.notFound().build();
	}

}
