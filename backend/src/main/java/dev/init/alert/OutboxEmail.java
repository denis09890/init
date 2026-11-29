package dev.init.alert;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** An email waiting to be sent, or sent (transactional outbox). */
@Entity
@Table(name = "email_outbox")
public class OutboxEmail {

	static final int BODY_MAX_LENGTH = 20000;

	static final int ERROR_MAX_LENGTH = 500;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long userId;

	@Column(nullable = false, length = 320)
	private String recipient;

	@Column(nullable = false, length = 200)
	private String subject;

	@Column(nullable = false, length = BODY_MAX_LENGTH)
	private String htmlBody;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	private Instant sentAt;

	@Column(nullable = false)
	private int attempts;

	@Column(length = ERROR_MAX_LENGTH)
	private String lastError;

	protected OutboxEmail() {
		// for JPA
	}

	public OutboxEmail(long userId, String recipient, String subject, String htmlBody, Instant now) {
		this.userId = userId;
		this.recipient = Objects.requireNonNull(recipient, "recipient");
		this.subject = Objects.requireNonNull(subject, "subject");
		this.htmlBody = Objects.requireNonNull(htmlBody, "htmlBody");
		this.createdAt = Objects.requireNonNull(now, "now");
	}

	void markSent(Instant now) {
		this.attempts++;
		this.sentAt = Objects.requireNonNull(now, "now");
		this.lastError = null;
	}

	void markFailed(String error) {
		this.attempts++;
		this.lastError = error == null ? "unknown error"
				: error.length() <= ERROR_MAX_LENGTH ? error : error.substring(0, ERROR_MAX_LENGTH);
	}

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public String getRecipient() {
		return recipient;
	}

	public String getSubject() {
		return subject;
	}

	public String getHtmlBody() {
		return htmlBody;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getSentAt() {
		return sentAt;
	}

	public int getAttempts() {
		return attempts;
	}

	public String getLastError() {
		return lastError;
	}

}
