package dev.init.alert;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sends what the outbox holds. Each email is marked sent or failed on its own, so one bad address
 * does not hold up the rest; a failed email is tried again on the next pass, up to
 * {@code init.alerts.max-attempts} times. Sent emails are removed after {@link #KEEP_SENT}.
 */
@Service
public class OutboxDispatcher {

	private static final Logger log = LoggerFactory.getLogger(OutboxDispatcher.class);

	static final int BATCH_SIZE = 50;

	static final Duration KEEP_SENT = Duration.ofDays(30);

	private final OutboxEmailRepository outbox;

	private final BrevoEmailSender sender;

	private final AlertProperties properties;

	private final Clock clock;

	OutboxDispatcher(OutboxEmailRepository outbox, BrevoEmailSender sender, AlertProperties properties, Clock clock) {
		this.outbox = outbox;
		this.sender = sender;
		this.properties = properties;
		this.clock = clock;
	}

	/** @return the number of emails sent */
	@Transactional
	public int run() {
		outbox.deleteSentBefore(clock.instant().minus(KEEP_SENT));
		if (!properties.isActive()) {
			return 0;
		}
		List<OutboxEmail> pending = outbox.findBySentAtIsNullAndAttemptsLessThanOrderByCreatedAtAscIdAsc(
				properties.maxAttempts(), Limit.of(BATCH_SIZE));
		int sent = 0;
		for (OutboxEmail email : pending) {
			try {
				sender.send(email.getRecipient(), email.getSubject(), email.getHtmlBody());
				email.markSent(clock.instant());
				sent++;
			}
			// any failure is recorded on this email only: an exception leaving the loop would roll back
			// the emails already marked as sent, and they would go out twice
			catch (RuntimeException ex) {
				email.markFailed(ex.getMessage());
				log.warn("Sending email {} failed (attempt {}): {}", email.getId(), email.getAttempts(), ex.getMessage());
			}
		}
		if (sent > 0) {
			log.info("Outbox: {} emails sent", sent);
		}
		return sent;
	}

}
