package dev.init.source.jsonld;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dev.init.source.JobSourceConnector;
import dev.init.source.NormalizedJob;
import dev.init.source.RawJob;
import dev.init.source.SourceFetchException;
import dev.init.source.SourceTarget;
import dev.init.source.SourceType;
import dev.init.source.http.SourceHttpClient;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

/**
 * Reads schema.org {@code JobPosting} JSON-LD from the job pages a career site links from its listing
 * pages, for sites that publish structured data on each job page but no job-board API.
 * <p>
 * The identifier is {@code <listing URL>|<job path prefix>}, for example
 * {@code https://careers.example.com/jobs/romania/{page}|/job/}. A {@code {page}} placeholder is
 * replaced by 1, 2, 3 ... until a page adds no new job link; without it only that one listing page is
 * read. Only links on the listing's own host whose path starts with the prefix are followed. robots.txt
 * is checked for every URL before it is fetched, and every request goes through the shared
 * rate-limited client. A job page that is gone (404 or 410) is skipped; any other failure fails the
 * whole run, so a partial fetch can never close postings that are still published. A listing page
 * after the first that is gone ends the paging.
 *
 * @see <a href="https://schema.org/JobPosting">schema.org JobPosting</a>
 */
@Component
public class JsonLdListingConnector implements JobSourceConnector {

	/** Safety limits, so a site that pages forever or links thousands of jobs cannot run away. */
	static final int MAX_LISTING_PAGES = 20;

	static final int MAX_JOB_PAGES = 300;

	private static final String PAGE_PLACEHOLDER = "{page}";

	private final SourceHttpClient http;

	private final JsonLdConnector jsonLd;

	public JsonLdListingConnector(SourceHttpClient http, JsonLdConnector jsonLd) {
		this.http = http;
		this.jsonLd = jsonLd;
	}

	@Override
	public SourceType type() {
		return SourceType.JSON_LD_LISTING;
	}

	@Override
	public List<RawJob> fetch(SourceTarget target) {
		if (target.type() != type()) {
			throw new IllegalArgumentException("Not a JSON-LD listing source: " + target);
		}
		Listing listing = Listing.parse(target.identifier());
		RobotsTxt robots = http.getTextIfPresent(listing.page(1).resolve("/robots.txt"))
			.map(content -> RobotsTxt.parse(content, JsonLdConnector.ROBOTS_TOKEN))
			.orElse(RobotsTxt.allowAll());

		Set<URI> jobPages = collectJobLinks(listing, robots);
		List<RawJob> jobs = new ArrayList<>();
		for (URI jobPage : jobPages) {
			if (!robots.isAllowed(pathAndQuery(jobPage))) {
				continue;
			}
			String html = getHtmlUnlessGone(jobPage);
			if (html != null) {
				jobs.addAll(jsonLd.extract(html, jobPage));
			}
		}
		return jobs;
	}

	/** The payload has the same shape as a single-page JSON-LD source, so normalizing is shared. */
	@Override
	public NormalizedJob normalize(RawJob job) {
		return jsonLd.normalize(job);
	}

	private Set<URI> collectJobLinks(Listing listing, RobotsTxt robots) {
		Set<URI> links = new LinkedHashSet<>();
		int lastPage = listing.paged() ? MAX_LISTING_PAGES : 1;
		for (int number = 1; number <= lastPage && links.size() < MAX_JOB_PAGES; number++) {
			URI page = listing.page(number);
			if (!robots.isAllowed(pathAndQuery(page))) {
				if (number == 1) {
					throw new SourceFetchException("robots.txt of " + page.getHost() + " disallows " + page);
				}
				break;
			}
			// past the last page some sites answer 404 instead of an empty list
			String html = number == 1 ? http.getHtml(page) : getHtmlUnlessGone(page);
			if (html == null) {
				break;
			}
			int before = links.size();
			for (URI link : jobLinks(html, page, listing.jobPathPrefix())) {
				if (links.size() < MAX_JOB_PAGES) {
					links.add(link);
				}
			}
			if (links.size() == before) {
				break;
			}
		}
		return links;
	}

	/** Links on the listing's own host whose path starts with the prefix, without query or fragment. */
	static List<URI> jobLinks(String html, URI page, String jobPathPrefix) {
		List<URI> links = new ArrayList<>();
		for (Element anchor : Jsoup.parse(html, page.toString()).select("a[href]")) {
			URI link;
			try {
				link = URI.create(anchor.absUrl("href"));
			}
			catch (IllegalArgumentException malformedLink) {
				continue;
			}
			boolean sameHost = page.getHost().equalsIgnoreCase(link.getHost());
			String path = link.getRawPath();
			if (sameHost && path != null && path.startsWith(jobPathPrefix)) {
				links.add(URI.create(page.getScheme() + "://" + link.getRawAuthority() + path));
			}
		}
		return links;
	}

	/** The page's HTML, or {@code null} if the site says it is gone (404 or 410). */
	private String getHtmlUnlessGone(URI page) {
		try {
			return http.getHtml(page);
		}
		catch (SourceFetchException ex) {
			int status = ex.statusCode().orElse(0);
			if (status == 404 || status == 410) {
				return null;
			}
			throw ex;
		}
	}

	private static String pathAndQuery(URI uri) {
		return uri.getRawPath() + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
	}

	/** A parsed identifier: the listing URL (maybe with {@code {page}}) and the job path prefix. */
	record Listing(String urlTemplate, String jobPathPrefix) {

		static Listing parse(String identifier) {
			int bar = identifier.indexOf('|');
			if (bar < 0) {
				throw invalid(identifier, "expected <listing URL>|<job path prefix>");
			}
			String template = identifier.substring(0, bar).strip();
			String prefix = identifier.substring(bar + 1).strip();
			if (!prefix.startsWith("/") || prefix.length() < 2) {
				throw invalid(identifier, "the job path prefix must start with / and not be the whole site");
			}
			Listing listing = new Listing(template, prefix);
			URI first;
			try {
				first = listing.page(1);
			}
			catch (IllegalArgumentException ex) {
				throw invalid(identifier, "the listing URL is not valid");
			}
			String scheme = first.getScheme() == null ? "" : first.getScheme().toLowerCase(Locale.ROOT);
			if (!(scheme.equals("https") || scheme.equals("http")) || first.getHost() == null) {
				throw invalid(identifier, "the listing URL must be an http(s) URL");
			}
			return listing;
		}

		boolean paged() {
			return urlTemplate.contains(PAGE_PLACEHOLDER);
		}

		URI page(int number) {
			return URI.create(urlTemplate.replace(PAGE_PLACEHOLDER, Integer.toString(number)));
		}

		private static IllegalArgumentException invalid(String identifier, String reason) {
			return new IllegalArgumentException("Invalid JSON-LD listing source '" + identifier + "': " + reason);
		}

	}

}
