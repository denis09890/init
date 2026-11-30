package dev.init.match;

import java.util.Comparator;
import java.util.List;

import dev.init.account.AccountService;
import dev.init.posting.PostingResponse;
import dev.init.posting.PostingSearchRepository;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Match scores of the signed-in user: for given postings, and the best matches of the feed. */
@RestController
@RequestMapping("/api/me")
class MatchController {

	/** How many feed postings are scored for recommendations; the feed holds a few hundred at most. */
	static final int FEED_LIMIT = 1000;

	private final AccountService accounts;

	private final PostingSearchRepository postings;

	private final MatchScorer scorer;

	MatchController(AccountService accounts, PostingSearchRepository postings, MatchScorer scorer) {
		this.accounts = accounts;
		this.postings = postings;
		this.scorer = scorer;
	}

	/** Scores for the postings on screen: {@code GET /api/me/matches?ids=4,8,15}. */
	@GetMapping("/matches")
	List<MatchScore> matches(OAuth2AuthenticationToken authentication,
			@RequestParam @Size(max = 100) List<Long> ids) {
		MatchProfile profile = profile(authentication);
		return postings.findByIds(ids).stream().map(posting -> scorer.score(profile, posting)).toList();
	}

	/**
	 * The feed's postings that fit the profile best, best first; ties go to the newer posting, and postings
	 * without a score (an empty profile) come last.
	 */
	@GetMapping("/recommendations")
	List<Recommendation> recommendations(OAuth2AuthenticationToken authentication,
			@RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
		MatchProfile profile = profile(authentication);
		// the feed comes newest first and the sort is stable, so equal scores keep that order
		return postings.findFeed(FEED_LIMIT)
			.stream()
			.map(posting -> new Recommendation(posting, scorer.score(profile, posting)))
			.sorted(Comparator.comparing((Recommendation recommendation) -> recommendation.match().score(),
					Comparator.nullsFirst(Comparator.<Integer>naturalOrder()))
				.reversed())
			.limit(size)
			.toList();
	}

	private MatchProfile profile(OAuth2AuthenticationToken authentication) {
		if (authentication == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}
		return accounts.current(authentication)
			.map(MatchProfile::of)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
	}

	record Recommendation(PostingResponse posting, MatchScore match) {
	}

}
