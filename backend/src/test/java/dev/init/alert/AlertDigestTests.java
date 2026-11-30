package dev.init.alert;

import java.time.Instant;
import java.util.List;

import dev.init.IntegrationTest;
import dev.init.account.AuthProvider;
import dev.init.account.UserAccount;
import dev.init.account.UserAccountRepository;
import dev.init.company.Company;
import dev.init.company.CompanyRepository;
import dev.init.company.CompanySource;
import dev.init.company.CompanySourceRepository;
import dev.init.posting.Posting;
import dev.init.posting.PostingRepository;
import dev.init.source.SourceRegion;
import dev.init.source.SourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static dev.init.TestData.internship;
import static org.assertj.core.api.Assertions.assertThat;

/** The digest writes one email per user into the outbox, and announces a posting only once. */
@IntegrationTest
@Transactional
class AlertDigestTests {

	private static final Instant OLD = Instant.parse("2026-11-01T10:00:00Z");

	@Autowired
	private AlertDigest digest;

	@Autowired
	private UserAccountRepository users;

	@Autowired
	private SavedSearchRepository searches;

	@Autowired
	private OutboxEmailRepository outbox;

	@Autowired
	private CompanyRepository companies;

	@Autowired
	private CompanySourceRepository sources;

	@Autowired
	private PostingRepository postings;

	private CompanySource source;

	private UserAccount student;

	@BeforeEach
	void setUp() {
		source = sources.save(new CompanySource(companies.save(new Company("Acme", "acme", null)), SourceType.GREENHOUSE,
				"acme", SourceRegion.GLOBAL));
		postings.save(internship(source, "old", "Java Intern (old)", OLD, OLD));
		student = users.save(new UserAccount(AuthProvider.GOOGLE, "sub-1", "Ana", "ana@example.com"));
	}

	@Test
	void queuesOneEmailWithTheNewPostingsOfEverySearch() {
		searches.save(new SavedSearch(student.getId(), "Java", "q=java", true, OLD.plusSeconds(60)));
		searches.save(new SavedSearch(student.getId(), "Everything", "", true, OLD.plusSeconds(60)));
		searches.save(new SavedSearch(student.getId(), "No alerts", "", false, OLD.plusSeconds(60)));
		Posting fresh = postings.save(internship(source, "new", "Java <Intern> & co", OLD, OLD.plusSeconds(3600)));

		assertThat(digest.run(false)).isEqualTo(1);

		List<OutboxEmail> emails = outbox.findByUserId(student.getId());
		assertThat(emails).hasSize(1);
		OutboxEmail email = emails.getFirst();
		assertThat(email.getRecipient()).isEqualTo("ana@example.com");
		assertThat(email.getSubject()).isEqualTo("2 new postings for your saved searches on Init");
		assertThat(email.getHtmlBody()).contains("Java &lt;Intern&gt; &amp; co")
			.contains("/postings/" + fresh.getId())
			.contains("Everything")
			.doesNotContain("Java Intern (old)")
			.doesNotContain("No alerts");
		assertThat(email.getSentAt()).isNull();
	}

	@Test
	void announcesAPostingOnlyOnce() {
		searches.save(new SavedSearch(student.getId(), "Java", "q=java", true, OLD.plusSeconds(60)));
		postings.save(internship(source, "new", "Java Intern", OLD, OLD.plusSeconds(3600)));

		assertThat(digest.run(false)).isEqualTo(1);
		assertThat(digest.run(true)).isZero();
		assertThat(outbox.findByUserId(student.getId())).hasSize(1);
	}

	@Test
	void waitsUntilASearchIsDue() {
		// alerts switched on just now: the first email comes after a day
		searches.save(new SavedSearch(student.getId(), "Java", "q=java", true, Instant.now()));
		Instant later = Instant.now().plusSeconds(3600);
		postings.save(internship(source, "new", "Java Intern", later, later));

		assertThat(digest.run(false)).isZero();
		assertThat(digest.run(true)).isEqualTo(1);
	}

	@Test
	void writesTheEmailInTheUsersLanguage() {
		student.changeLanguage("ro");
		searches.save(new SavedSearch(student.getId(), "Java", "q=java", true, OLD.plusSeconds(60)));
		postings.save(internship(source, "new", "Java Intern", OLD, OLD.plusSeconds(3600)));

		digest.run(false);

		assertThat(outbox.findByUserId(student.getId()).getFirst().getSubject())
			.isEqualTo("1 anunț nou pentru căutările tale salvate pe Init");
	}

	@Test
	void skipsUsersWithoutAnEmailAddress() {
		UserAccount hidden = users.save(new UserAccount(AuthProvider.GITHUB, "7", "Bob", null));
		searches.save(new SavedSearch(hidden.getId(), "Java", "q=java", true, OLD.plusSeconds(60)));
		postings.save(internship(source, "new", "Java Intern", OLD, OLD.plusSeconds(3600)));

		assertThat(digest.run(false)).isZero();
	}

}
