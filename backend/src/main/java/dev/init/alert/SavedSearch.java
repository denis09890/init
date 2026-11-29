package dev.init.alert;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A search a user saved, optionally with a daily email of its new postings. */
@Entity
@Table(name = "saved_searches")
public class SavedSearch {

	public static final int NAME_MAX_LENGTH = 100;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long userId;

	@Column(nullable = false, length = NAME_MAX_LENGTH)
	private String name;

	/** The postings API query string, see {@link SavedSearchQuery}. */
	@Column(nullable = false, length = SavedSearchQuery.MAX_LENGTH)
	private String query;

	@Column(nullable = false)
	private boolean emailAlerts;

	@Column(nullable = false)
	private Instant lastViewedAt;

	@Column(nullable = false)
	private Instant lastAlertedAt;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected SavedSearch() {
		// for JPA
	}

	public SavedSearch(long userId, String name, String query, boolean emailAlerts, Instant now) {
		this.userId = userId;
		this.name = Objects.requireNonNull(name, "name");
		this.query = Objects.requireNonNull(query, "query");
		this.emailAlerts = emailAlerts;
		this.lastViewedAt = Objects.requireNonNull(now, "now");
		this.lastAlertedAt = now;
		this.createdAt = now;
	}

	/** Changes the search; switching alerts on starts them from now, not from the last email. */
	public void update(String name, String query, boolean emailAlerts, Instant now) {
		if (emailAlerts && !this.emailAlerts) {
			this.lastAlertedAt = now;
		}
		if (!this.query.equals(query)) {
			this.lastViewedAt = now;
		}
		this.name = Objects.requireNonNull(name, "name");
		this.query = Objects.requireNonNull(query, "query");
		this.emailAlerts = emailAlerts;
	}

	public void markViewed(Instant now) {
		this.lastViewedAt = Objects.requireNonNull(now, "now");
	}

	public void markAlerted(Instant now) {
		this.lastAlertedAt = Objects.requireNonNull(now, "now");
	}

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public String getName() {
		return name;
	}

	public String getQuery() {
		return query;
	}

	public boolean isEmailAlerts() {
		return emailAlerts;
	}

	public Instant getLastViewedAt() {
		return lastViewedAt;
	}

	public Instant getLastAlertedAt() {
		return lastAlertedAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
