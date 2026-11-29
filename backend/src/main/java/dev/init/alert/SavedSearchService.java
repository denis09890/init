package dev.init.alert;

import java.time.Clock;
import java.util.List;

import dev.init.account.UserAccount;
import dev.init.posting.PostingSearchRepository;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** The saved searches of one user. */
@Service
public class SavedSearchService {

	static final int MAX_PER_USER = 20;

	private final SavedSearchRepository searches;

	private final PostingSearchRepository postings;

	private final Validator validator;

	private final Clock clock;

	SavedSearchService(SavedSearchRepository searches, PostingSearchRepository postings, Validator validator,
			Clock clock) {
		this.searches = searches;
		this.postings = postings;
		this.validator = validator;
		this.clock = clock;
	}

	/** In the order they were saved, each with the number of postings that are new since it was last opened. */
	@Transactional(readOnly = true)
	public List<SavedSearchResponse> list(UserAccount user) {
		return searches.findByUserIdOrderByCreatedAtAscIdAsc(user.getId()).stream().map(this::response).toList();
	}

	/**
	 * @throws IllegalArgumentException for an invalid query, alerts without an email address, or too many searches
	 */
	@Transactional
	public SavedSearchResponse create(UserAccount user, SavedSearchRequest request) {
		check(user, request);
		if (searches.countByUserId(user.getId()) >= MAX_PER_USER) {
			throw new IllegalArgumentException("You can save at most " + MAX_PER_USER + " searches.");
		}
		SavedSearch search = searches.save(new SavedSearch(user.getId(), request.name().strip(), request.query(),
				request.emailAlerts(), clock.instant()));
		return response(search);
	}

	@Transactional
	public SavedSearchResponse update(UserAccount user, long id, SavedSearchRequest request) {
		check(user, request);
		SavedSearch search = find(user, id);
		search.update(request.name().strip(), request.query(), request.emailAlerts(), clock.instant());
		return response(search);
	}

	/** The user opened the search: its postings are no longer new. */
	@Transactional
	public SavedSearchResponse markViewed(UserAccount user, long id) {
		SavedSearch search = find(user, id);
		search.markViewed(clock.instant());
		return response(search);
	}

	@Transactional
	public void delete(UserAccount user, long id) {
		searches.delete(find(user, id));
	}

	private void check(UserAccount user, SavedSearchRequest request) {
		SavedSearchQuery.parse(request.query(), validator);
		if (request.emailAlerts() && user.getEmail() == null) {
			throw new IllegalArgumentException(
					"Your account has no email address to send alerts to. Sign in with Google, or make your GitHub email public.");
		}
	}

	private SavedSearch find(UserAccount user, long id) {
		return searches.findByIdAndUserId(id, user.getId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No saved search with id " + id));
	}

	private SavedSearchResponse response(SavedSearch search) {
		long newPostings = postings.countNewSince(SavedSearchQuery.parse(search.getQuery(), validator),
				search.getLastViewedAt());
		return SavedSearchResponse.of(search, newPostings);
	}

}
