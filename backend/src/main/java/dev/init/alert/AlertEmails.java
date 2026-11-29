package dev.init.alert;

import java.util.ArrayList;
import java.util.List;

import dev.init.posting.PostingResponse;
import org.springframework.web.util.HtmlUtils;

/**
 * Writes the alert email: per saved search, its new postings as links to Init's posting pages, and a
 * link to switch the alerts off. Every value from a posting or a user is HTML-escaped.
 */
final class AlertEmails {

	/** Postings listed in one email, over all its searches; the rest are on the site. */
	static final int MAX_POSTINGS = 30;

	private static final int TITLE_MAX_LENGTH = 150;

	private AlertEmails() {
	}

	record Section(String searchName, List<PostingResponse> postings) {
	}

	record Email(String subject, String html) {
	}

	static Email of(List<Section> sections, String baseUrl) {
		int total = sections.stream().mapToInt(section -> section.postings().size()).sum();
		String subject = total == 1 ? "1 new posting for your saved searches on Init"
				: total + " new postings for your saved searches on Init";
		List<Section> shown = limit(sections, MAX_POSTINGS);
		String html = html(shown, total, baseUrl);
		// a guard for very long company names; the outbox column has a fixed size
		for (int max = MAX_POSTINGS - 5; html.length() > OutboxEmail.BODY_MAX_LENGTH && max > 0; max -= 5) {
			html = html(limit(sections, max), total, baseUrl);
		}
		return new Email(subject, html);
	}

	private static List<Section> limit(List<Section> sections, int max) {
		List<Section> limited = new ArrayList<>();
		int left = max;
		for (Section section : sections) {
			if (left <= 0) {
				break;
			}
			List<PostingResponse> postings = section.postings().subList(0, Math.min(left, section.postings().size()));
			limited.add(new Section(section.searchName(), postings));
			left -= postings.size();
		}
		return limited;
	}

	private static String html(List<Section> sections, int total, String baseUrl) {
		StringBuilder html = new StringBuilder();
		html.append("<!doctype html><html><body style=\"font-family:Arial,sans-serif;color:#0f172a;line-height:1.5\">");
		html.append("<h1 style=\"font-size:20px\">New early-career postings</h1>");
		int shown = 0;
		for (Section section : sections) {
			html.append("<h2 style=\"font-size:16px;margin-top:24px\">").append(escape(section.searchName())).append("</h2><ul>");
			for (PostingResponse posting : section.postings()) {
				html.append("<li style=\"margin-bottom:8px\"><a href=\"").append(escape(baseUrl + "/postings/" + posting.id()))
					.append("\">").append(escape(shorten(posting.title()))).append("</a> &middot; ")
					.append(escape(posting.company().name()));
				if (!posting.locations().isEmpty()) {
					html.append(" &middot; ").append(escape(String.join(", ", posting.locations())));
				}
				html.append("</li>");
				shown++;
			}
			html.append("</ul>");
		}
		if (shown < total) {
			html.append("<p>And ").append(total - shown).append(" more on <a href=\"").append(escape(baseUrl + "/searches"))
				.append("\">your saved searches</a>.</p>");
		}
		html.append("<p style=\"margin-top:32px;font-size:12px;color:#64748b\">You get this email because you switched on ")
			.append("alerts for these searches on Init. <a href=\"").append(escape(baseUrl + "/searches"))
			.append("\">Manage or switch off alerts</a>.</p>");
		html.append("</body></html>");
		return html.toString();
	}

	private static String shorten(String title) {
		return title.length() <= TITLE_MAX_LENGTH ? title : title.substring(0, TITLE_MAX_LENGTH - 1) + "…";
	}

	private static String escape(String text) {
		return HtmlUtils.htmlEscape(text, "UTF-8");
	}

}
