package dev.init.alert;

import java.util.ArrayList;
import java.util.List;

import dev.init.posting.PostingResponse;
import org.springframework.web.util.HtmlUtils;

/**
 * Writes the alert email, in English or Romanian: per saved search, its new postings as links to Init's
 * posting pages, and a link to switch the alerts off. Every value from a posting or a user is
 * HTML-escaped. The postings themselves stay in the language the company wrote them in.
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

	/** The fixed text of the email in one language; {@code %s} and {@code %d} are filled in. */
	private record Texts(String subjectOne, String subjectFew, String subjectMany, String heading, String more,
			String moreLink, String footer, String footerLink) {

		static final Texts EN = new Texts("1 new posting for your saved searches on Init",
				"%d new postings for your saved searches on Init", "%d new postings for your saved searches on Init",
				"New early-career postings", "And %d more on ", "your saved searches",
				"You get this email because you switched on alerts for these searches on Init. ",
				"Manage or switch off alerts");

		static final Texts RO = new Texts("1 anunț nou pentru căutările tale salvate pe Init",
				"%d anunțuri noi pentru căutările tale salvate pe Init",
				"%d de anunțuri noi pentru căutările tale salvate pe Init", "Anunțuri noi pentru început de carieră",
				"Și încă %d în ", "căutările tale salvate",
				"Primești acest email pentru că ai pornit alertele pentru aceste căutări pe Init. ",
				"Gestionează sau oprește alertele");

		static Texts of(String language) {
			return "ro".equals(language) ? RO : EN;
		}

		/** Romanian says "2 anunțuri" but "20 de anunțuri"; English has one plural. */
		String subject(int count) {
			if (count == 1) {
				return subjectOne;
			}
			int lastTwo = count % 100;
			return (lastTwo >= 1 && lastTwo <= 19 ? subjectFew : subjectMany).formatted(count);
		}

	}

	/**
	 * @param language {@code en} or {@code ro}; anything else is English
	 */
	static Email of(List<Section> sections, String baseUrl, String language) {
		Texts texts = Texts.of(language);
		int total = sections.stream().mapToInt(section -> section.postings().size()).sum();
		List<Section> shown = limit(sections, MAX_POSTINGS);
		String html = html(shown, total, baseUrl, texts);
		// a guard for very long company names; the outbox column has a fixed size
		for (int max = MAX_POSTINGS - 5; html.length() > OutboxEmail.BODY_MAX_LENGTH && max > 0; max -= 5) {
			html = html(limit(sections, max), total, baseUrl, texts);
		}
		return new Email(texts.subject(total), html);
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

	private static String html(List<Section> sections, int total, String baseUrl, Texts texts) {
		String searchesUrl = escape(baseUrl + "/searches");
		StringBuilder html = new StringBuilder();
		html.append("<!doctype html><html><body style=\"font-family:Arial,sans-serif;color:#0f172a;line-height:1.5\">");
		html.append("<h1 style=\"font-size:20px\">").append(escape(texts.heading())).append("</h1>");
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
			html.append("<p>").append(escape(texts.more().formatted(total - shown))).append("<a href=\"").append(searchesUrl)
				.append("\">").append(escape(texts.moreLink())).append("</a>.</p>");
		}
		html.append("<p style=\"margin-top:32px;font-size:12px;color:#64748b\">").append(escape(texts.footer()))
			.append("<a href=\"").append(searchesUrl).append("\">").append(escape(texts.footerLink())).append("</a>.</p>");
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
