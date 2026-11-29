package dev.init.alert;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code POST /api/me/searches} and {@code PUT /api/me/searches/{id}}.
 *
 * @param query the postings API query string, e.g. {@code q=java&city=cluj}
 * @param emailAlerts a daily email with the new postings; needs an account with an email address
 */
public record SavedSearchRequest(@NotBlank @Size(max = SavedSearch.NAME_MAX_LENGTH) String name,
		@NotNull @Size(max = SavedSearchQuery.MAX_LENGTH) String query, boolean emailAlerts) {

}
