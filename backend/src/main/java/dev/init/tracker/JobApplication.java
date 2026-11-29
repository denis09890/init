package dev.init.tracker;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A posting a user follows in the application tracker, with a status and a private note. */
@Entity
@Table(name = "applications")
public class JobApplication {

	public static final int NOTE_MAX_LENGTH = 1000;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long userId;

	@Column(nullable = false, updatable = false)
	private Long postingId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private ApplicationStatus status;

	@Column(length = NOTE_MAX_LENGTH)
	private String note;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected JobApplication() {
		// for JPA
	}

	public JobApplication(long userId, long postingId, ApplicationStatus status, String note, Instant now) {
		this.userId = userId;
		this.postingId = postingId;
		this.status = Objects.requireNonNull(status, "status");
		this.note = note;
		this.createdAt = Objects.requireNonNull(now, "now");
		this.updatedAt = now;
	}

	public void update(ApplicationStatus status, String note, Instant now) {
		this.status = Objects.requireNonNull(status, "status");
		this.note = note;
		this.updatedAt = Objects.requireNonNull(now, "now");
	}

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public Long getPostingId() {
		return postingId;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public String getNote() {
		return note;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
