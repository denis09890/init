package dev.init.company;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import dev.init.IntegrationTest;
import dev.init.posting.PostingRepository;
import dev.init.source.SourceRegion;
import dev.init.source.SourceType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static dev.init.TestData.internship;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
@Transactional
class HiringNowApiTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CompanyRepository companies;

	@Autowired
	private CompanySourceRepository sources;

	@Autowired
	private PostingRepository postings;

	@Test
	void ranksCompaniesByTheirRecentEarlyCareerPostings() throws Exception {
		Instant recent = Instant.now().minus(2, ChronoUnit.DAYS);
		Instant old = Instant.now().minus(60, ChronoUnit.DAYS);
		CompanySource acme = source("Acme", "acme");
		CompanySource bolt = source("Bolt", "bolt");
		CompanySource quiet = source("Quiet", "quiet");
		postings.save(internship(acme, "a1", "Intern 1", recent, recent));
		postings.save(internship(bolt, "b1", "Intern 1", recent, recent));
		postings.save(internship(bolt, "b2", "Intern 2", recent, recent));
		// posted long ago, although Init saw it only now
		postings.save(internship(acme, "a2", "Intern 2", old, recent));
		postings.save(internship(quiet, "q1", "Intern 1", old, old));

		mockMvc.perform(get("/api/companies/hiring-now"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].slug").value("bolt"))
			.andExpect(jsonPath("$[0].newPostings").value(2))
			.andExpect(jsonPath("$[1].slug").value("acme"))
			.andExpect(jsonPath("$[1].newPostings").value(1));
	}

	private CompanySource source(String name, String slug) {
		return sources.save(new CompanySource(companies.save(new Company(name, slug, null)), SourceType.GREENHOUSE, slug,
				SourceRegion.GLOBAL));
	}

}
