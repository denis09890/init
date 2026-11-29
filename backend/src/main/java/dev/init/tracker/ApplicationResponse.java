package dev.init.tracker;

import java.time.Instant;

import dev.init.posting.PostingResponse;

/** A tracked posting, open or closed, with where the application stands. */
public record ApplicationResponse(PostingResponse posting, ApplicationStatus status, String note, Instant createdAt,
		Instant updatedAt) {

	static ApplicationResponse of(JobApplication application, PostingResponse posting) {
		return new ApplicationResponse(posting, application.getStatus(), application.getNote(),
				application.getCreatedAt(), application.getUpdatedAt());
	}

}
