package dev.init.tracker;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of {@code PUT /api/me/applications/{postingId}}. */
public record ApplicationRequest(@NotNull ApplicationStatus status, @Size(max = JobApplication.NOTE_MAX_LENGTH) String note) {

}
