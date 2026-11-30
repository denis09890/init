package dev.init.source.jsonld;

import java.net.URI;
import java.time.Instant;
import java.util.List;

import dev.init.source.Fixtures;
import dev.init.source.NormalizedJob;
import dev.init.source.RawJob;
import dev.init.source.SourceFetchException;
import dev.init.source.SourceTarget;
import dev.init.source.SourceType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class JsonLdListingConnectorTests {

	private static final String SITE = "https://careers.example.com";

	private static final String IDENTIFIER = SITE + "/jobs/romania/{page}|/job/";

	private static final String JOB_101 = SITE + "/job/bucharest/junior-data-analyst/101";

	private static final String JOB_102 = SITE + "/job/cluj/marketing-intern/102";

	private static final String JOB_103 = SITE + "/job/iasi/support-engineer/103";

	private final Fixtures.MockedHttp http = Fixtures.mockedHttp();

	private final MockRestServiceServer server = http.server();

	private final JsonLdListingConnector connector = new JsonLdListingConnector(http.client(),
			new JsonLdConnector(http.client(), Fixtures.objectMapper()));

	@Test
	void followsListingPagesUntilNoNewLinkAppearsAndReadsEveryJobPageOnce() {
		expectRobots(HttpStatus.NOT_FOUND, null);
		expectListingPages(3);
		expectJob(JOB_101, "R-101", "Junior Data Analyst");
		expectJob(JOB_102, "R-102", "Marketing Intern");
		expectJob(JOB_103, "R-103", "Support Engineer");

		List<RawJob> jobs = fetch();

		server.verify();
		assertThat(jobs).extracting(RawJob::externalId).containsExactly("R-101", "R-102", "R-103");
	}

	@Test
	void skipsAJobPageThatIsGoneButFailsTheRunOnAnyOtherError() {
		expectRobots(HttpStatus.NOT_FOUND, null);
		expectListingPages(3);
		expectJob(JOB_101, "R-101", "Junior Data Analyst");
		server.expect(requestTo(JOB_102)).andRespond(withStatus(HttpStatus.NOT_FOUND));
		expectJob(JOB_103, "R-103", "Support Engineer");
		assertThat(fetch()).extracting(RawJob::externalId).containsExactly("R-101", "R-103");

		server.reset();
		expectRobots(HttpStatus.NOT_FOUND, null);
		expectListingPages(3);
		server.expect(requestTo(JOB_101)).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
		assertThatThrownBy(this::fetch).isInstanceOf(SourceFetchException.class).hasMessageContaining("500");
	}

	@Test
	void aListingPageThatIsGoneEndsThePaging() {
		expectRobots(HttpStatus.NOT_FOUND, null);
		expectListingPages(1);
		server.expect(requestTo(SITE + "/jobs/romania/2")).andRespond(withStatus(HttpStatus.NOT_FOUND));
		expectJob(JOB_101, "R-101", "Junior Data Analyst");
		expectJob(JOB_102, "R-102", "Marketing Intern");

		assertThat(fetch()).hasSize(2);
		server.verify();
	}

	@Test
	void neverFetchesPagesDisallowedByRobotsTxt() {
		expectRobots(HttpStatus.OK, "User-agent: *\nDisallow: /job/cluj/\n");
		expectListingPages(3);
		expectJob(JOB_101, "R-101", "Junior Data Analyst");
		expectJob(JOB_103, "R-103", "Support Engineer");

		assertThat(fetch()).extracting(RawJob::externalId).containsExactly("R-101", "R-103");
		server.verify();

		server.reset();
		expectRobots(HttpStatus.OK, "User-agent: InitBot\nDisallow: /jobs/\n");
		assertThatThrownBy(this::fetch).isInstanceOf(SourceFetchException.class).hasMessageContaining("robots.txt");
		server.verify();
	}

	@Test
	void readsASingleListingPageWhenTheUrlHasNoPagePlaceholder() {
		expectRobots(HttpStatus.NOT_FOUND, null);
		server.expect(requestTo(SITE + "/jobs/romania/1"))
			.andRespond(withSuccess(Fixtures.read("jsonld/listing-page-1.html"), MediaType.TEXT_HTML));
		expectJob(JOB_101, "R-101", "Junior Data Analyst");
		expectJob(JOB_102, "R-102", "Marketing Intern");

		List<RawJob> jobs = connector.fetch(
				SourceTarget.of(SourceType.JSON_LD_LISTING, SITE + "/jobs/romania/1 | /job/"));

		assertThat(jobs).hasSize(2);
		server.verify();
	}

	@Test
	void normalizesLikeASingleJsonLdPageWithTheJobPageAsUrl() {
		expectRobots(HttpStatus.NOT_FOUND, null);
		expectListingPages(3);
		expectJob(JOB_101, "R-101", "Junior Data Analyst");
		expectJob(JOB_102, "R-102", "Marketing Intern");
		expectJob(JOB_103, "R-103", "Support Engineer");

		NormalizedJob job = connector.normalize(fetch().getFirst());

		assertThat(job.externalId()).isEqualTo("R-101");
		assertThat(job.title()).isEqualTo("Junior Data Analyst");
		assertThat(job.url()).isEqualTo(JOB_101);
		assertThat(job.locations()).containsExactly("Bucharest");
		assertThat(job.countryCode()).isEqualTo("RO");
		assertThat(job.postedAt()).isEqualTo(Instant.parse("2026-11-20T00:00:00Z"));
		assertThat(job.employmentType()).isEqualTo("Full time");
		assertThat(job.description()).isEqualTo("Short description for the test.");
	}

	@Test
	void keepsOnlyLinksOnTheListingHostUnderThePrefix() {
		List<URI> links = JsonLdListingConnector.jobLinks(Fixtures.read("jsonld/listing-page-2.html"),
				URI.create(SITE + "/jobs/romania/2"), "/job/");

		assertThat(links).containsExactly(URI.create(JOB_102), URI.create(JOB_103));
	}

	@Test
	void rejectsMalformedIdentifiers() {
		for (String identifier : List.of(SITE + "/jobs", SITE + "/jobs|job/", SITE + "/jobs|/",
				"careers.example.com/jobs|/job/", "ftp://careers.example.com/jobs|/job/")) {
			assertThatThrownBy(() -> connector.fetch(SourceTarget.of(SourceType.JSON_LD_LISTING, identifier)))
				.as(identifier)
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Invalid JSON-LD listing source");
		}
	}

	private List<RawJob> fetch() {
		return connector.fetch(SourceTarget.of(SourceType.JSON_LD_LISTING, IDENTIFIER));
	}

	private void expectRobots(HttpStatus status, String body) {
		server.expect(requestTo(SITE + "/robots.txt"))
			.andRespond(body == null ? withStatus(status) : withSuccess(body, MediaType.TEXT_PLAIN));
	}

	private void expectListingPages(int count) {
		for (int number = 1; number <= count; number++) {
			server.expect(requestTo(SITE + "/jobs/romania/" + number))
				.andRespond(withSuccess(Fixtures.read("jsonld/listing-page-" + number + ".html"), MediaType.TEXT_HTML));
		}
	}

	private void expectJob(String url, String id, String title) {
		server.expect(requestTo(url)).andRespond(withSuccess(jobPage(id, title), MediaType.TEXT_HTML));
	}

	/** A job page with one JobPosting and no url of its own, so the page URL is used. */
	private static String jobPage(String id, String title) {
		return """
				<!doctype html>
				<html lang="en"><head><title>%2$s</title>
				<script type="application/ld+json">
				{
				  "@context": "https://schema.org",
				  "@type": "JobPosting",
				  "title": "%2$s",
				  "identifier": { "@type": "PropertyValue", "name": "Job ID", "value": "%1$s" },
				  "datePosted": "2026-11-20",
				  "employmentType": "Full time",
				  "description": "<p>Short description for the test.</p>",
				  "jobLocation": [{ "@type": "Place", "address": { "@type": "PostalAddress",
				    "addressLocality": "Bucharest", "addressCountry": "RO" } }]
				}
				</script></head><body><h1>%2$s</h1></body></html>
				""".formatted(id, title);
	}

}
