package dev.init.alert;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.init.classification.Domain;
import dev.init.classification.OpportunityType;
import dev.init.posting.PostingSearchRequest;
import dev.init.source.RemoteType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

/**
 * Reads a saved search: the query string of {@code GET /api/postings} without the page
 * ({@code q=java&city=cluj&type=INTERNSHIP}), exactly what the frontend has in its URL (ADR 0005). Every
 * parameter the feed accepts is accepted here with the same meaning; anything else is an error, so a
 * saved search cannot silently match more than its owner expects.
 */
final class SavedSearchQuery {

	static final int MAX_LENGTH = 1000;

	/** The feed's filters; {@code page} and {@code size} are accepted and ignored. */
	private static final Set<String> KNOWN = Set.of("q", "domain", "type", "company", "city", "remote", "language",
			"paid", "earlyCareer", "romaniaOnly", "page", "size");

	private SavedSearchQuery() {
	}

	/**
	 * @throws IllegalArgumentException for an unknown parameter or a value the feed would reject
	 */
	static PostingSearchRequest parse(String query, Validator validator) {
		if (query == null || query.length() > MAX_LENGTH) {
			throw new IllegalArgumentException("The search must be at most " + MAX_LENGTH + " characters.");
		}
		Map<String, List<String>> params = params(query);
		for (String name : params.keySet()) {
			if (!KNOWN.contains(name)) {
				throw new IllegalArgumentException("Unknown search parameter: " + name);
			}
		}
		PostingSearchRequest request = new PostingSearchRequest(single(params, "q"),
				values(params, "domain", Domain.class), values(params, "type", OpportunityType.class),
				single(params, "company"), single(params, "city"), value(params, "remote", RemoteType.class),
				single(params, "language"), bool(params, "paid"), bool(params, "earlyCareer"),
				bool(params, "romaniaOnly"), null, null);
		Set<ConstraintViolation<PostingSearchRequest>> violations = validator.validate(request);
		if (!violations.isEmpty()) {
			ConstraintViolation<PostingSearchRequest> first = violations.iterator().next();
			throw new IllegalArgumentException("Invalid search parameter " + first.getPropertyPath() + ": "
					+ first.getMessage());
		}
		return request;
	}

	private static Map<String, List<String>> params(String query) {
		Map<String, List<String>> params = new LinkedHashMap<>();
		String trimmed = query.startsWith("?") ? query.substring(1) : query;
		for (String pair : trimmed.split("&")) {
			if (pair.isEmpty()) {
				continue;
			}
			int equals = pair.indexOf('=');
			String name = decode(equals < 0 ? pair : pair.substring(0, equals));
			String value = equals < 0 ? "" : decode(pair.substring(equals + 1));
			params.computeIfAbsent(name, key -> new ArrayList<>()).add(value);
		}
		return params;
	}

	private static String decode(String text) {
		try {
			return URLDecoder.decode(text, StandardCharsets.UTF_8);
		}
		catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("The search is not a valid query string.");
		}
	}

	private static String single(Map<String, List<String>> params, String name) {
		List<String> values = params.get(name);
		if (values == null) {
			return null;
		}
		if (values.size() > 1) {
			throw new IllegalArgumentException("Search parameter " + name + " is repeated.");
		}
		return values.getFirst();
	}

	/** Repeated or comma-separated, like the feed. */
	private static <E extends Enum<E>> List<E> values(Map<String, List<String>> params, String name, Class<E> type) {
		List<String> raw = params.get(name);
		if (raw == null) {
			return null;
		}
		List<E> values = new ArrayList<>();
		for (String value : raw) {
			for (String part : value.split(",")) {
				if (!part.isBlank()) {
					values.add(constant(type, name, part.strip()));
				}
			}
		}
		return values;
	}

	private static <E extends Enum<E>> E value(Map<String, List<String>> params, String name, Class<E> type) {
		String value = single(params, name);
		return value == null || value.isBlank() ? null : constant(type, name, value.strip());
	}

	private static <E extends Enum<E>> E constant(Class<E> type, String name, String value) {
		try {
			return Enum.valueOf(type, value);
		}
		catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("Unknown value for search parameter " + name + ": " + value);
		}
	}

	private static Boolean bool(Map<String, List<String>> params, String name) {
		String value = single(params, name);
		if (value == null) {
			return null;
		}
		return switch (value) {
			case "true" -> true;
			case "false" -> false;
			default -> throw new IllegalArgumentException("Search parameter " + name + " must be true or false.");
		};
	}

}
