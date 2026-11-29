package dev.init.alert;

import java.util.List;

import dev.init.account.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The signed-in user's saved searches. */
@RestController
@RequestMapping("/api/me/searches")
class SavedSearchController {

	private final AccountService accounts;

	private final SavedSearchService searches;

	SavedSearchController(AccountService accounts, SavedSearchService searches) {
		this.accounts = accounts;
		this.searches = searches;
	}

	@GetMapping
	List<SavedSearchResponse> list(OAuth2AuthenticationToken authentication) {
		return searches.list(accounts.signedIn(authentication));
	}

	@PostMapping
	ResponseEntity<SavedSearchResponse> create(OAuth2AuthenticationToken authentication,
			@Valid @RequestBody SavedSearchRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(searches.create(accounts.signedIn(authentication), request));
	}

	@PutMapping("/{id}")
	SavedSearchResponse update(OAuth2AuthenticationToken authentication, @PathVariable long id,
			@Valid @RequestBody SavedSearchRequest request) {
		return searches.update(accounts.signedIn(authentication), id, request);
	}

	/** Called when the user opens the search, so its new postings stop counting as new. */
	@PostMapping("/{id}/viewed")
	SavedSearchResponse viewed(OAuth2AuthenticationToken authentication, @PathVariable long id) {
		return searches.markViewed(accounts.signedIn(authentication), id);
	}

	@DeleteMapping("/{id}")
	ResponseEntity<Void> delete(OAuth2AuthenticationToken authentication, @PathVariable long id) {
		searches.delete(accounts.signedIn(authentication), id);
		return ResponseEntity.noContent().build();
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail invalid(IllegalArgumentException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

}
