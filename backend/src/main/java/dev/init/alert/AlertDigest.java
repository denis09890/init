package dev.init.alert;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.init.account.UserAccount;
import dev.init.account.UserAccountRepository;
import dev.init.posting.PostingResponse;
import dev.init.posting.PostingSearchRepository;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Collects, for every user with alerts on, the postings that are new since their last alert, and
 * writes one email per user into the outbox. Writing the email and advancing {@code last_alerted_at}
 * happen in one transaction, so a posting is announced once: never twice, and never lost because a
 * send failed (the outbox retries it).
 */
@Service
public class AlertDigest {

	private static final Logger log = LoggerFactory.getLogger(AlertDigest.class);

	private final SavedSearchRepository searches;

	private final UserAccountRepository users;

	private final PostingSearchRepository postings;

	private final OutboxEmailRepository outbox;

	private final AlertProperties properties;

	private final Validator validator;

	private final Clock clock;

	AlertDigest(SavedSearchRepository searches, UserAccountRepository users, PostingSearchRepository postings,
			OutboxEmailRepository outbox, AlertProperties properties, Validator validator, Clock clock) {
		this.searches = searches;
		this.users = users;
		this.postings = postings;
		this.outbox = outbox;
		this.properties = properties;
		this.validator = validator;
		this.clock = clock;
	}

	/**
	 * Handles the searches whose last alert is at least {@code init.alerts.digest-interval} old. Safe
	 * to call often: the free hosting sleeps when idle and restarts on the next visit, so the job
	 * checks what is due instead of trusting a timer.
	 *
	 * @param everySearch also the searches that are not due yet (the dev-only trigger)
	 * @return the number of emails written to the outbox
	 */
	@Transactional
	public int run(boolean everySearch) {
		Instant now = clock.instant();
		Instant dueBefore = everySearch ? now : now.minus(properties.digestInterval());
		Map<Long, List<SavedSearch>> byUser = new LinkedHashMap<>();
		for (SavedSearch search : searches.findByEmailAlertsTrueAndLastAlertedAtLessThanEqualOrderByUserIdAscIdAsc(dueBefore)) {
			byUser.computeIfAbsent(search.getUserId(), id -> new ArrayList<>()).add(search);
		}
		int emails = 0;
		for (Map.Entry<Long, List<SavedSearch>> entry : byUser.entrySet()) {
			UserAccount user = users.findById(entry.getKey()).orElse(null);
			if (user == null || user.getEmail() == null) {
				continue;
			}
			List<AlertEmails.Section> sections = new ArrayList<>();
			for (SavedSearch search : entry.getValue()) {
				List<PostingResponse> found = newPostings(search);
				if (!found.isEmpty()) {
					sections.add(new AlertEmails.Section(search.getName(), found));
				}
				search.markAlerted(now);
			}
			if (!sections.isEmpty()) {
				AlertEmails.Email email = AlertEmails.of(sections, properties.baseUrl(), user.getLanguage());
				outbox.save(new OutboxEmail(user.getId(), user.getEmail(), email.subject(), email.html(), now));
				emails++;
			}
		}
		if (emails > 0) {
			log.info("Alert digest: {} emails queued", emails);
		}
		return emails;
	}

	private List<PostingResponse> newPostings(SavedSearch search) {
		try {
			return postings.findNewSince(SavedSearchQuery.parse(search.getQuery(), validator), search.getLastAlertedAt(),
					properties.maxPostingsPerSearch());
		}
		catch (IllegalArgumentException ex) {
			// saved before a filter changed; the user sees the error when they open it
			log.warn("Saved search {} cannot be read: {}", search.getId(), ex.getMessage());
			return List.of();
		}
	}

}
