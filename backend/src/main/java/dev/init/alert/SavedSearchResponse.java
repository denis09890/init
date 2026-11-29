package dev.init.alert;

import java.time.Instant;

/**
 * A saved search.
 *
 * @param newPostings postings matching it that Init first saw after {@code lastViewedAt}
 */
public record SavedSearchResponse(long id, String name, String query, boolean emailAlerts, long newPostings,
		Instant lastViewedAt, Instant createdAt) {

	static SavedSearchResponse of(SavedSearch search, long newPostings) {
		return new SavedSearchResponse(search.getId(), search.getName(), search.getQuery(), search.isEmailAlerts(),
				newPostings, search.getLastViewedAt(), search.getCreatedAt());
	}

}
