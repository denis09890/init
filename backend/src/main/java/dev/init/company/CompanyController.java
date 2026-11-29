package dev.init.company;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/companies")
class CompanyController {

	/** What "now" means for {@code /hiring-now}. */
	static final Duration HIRING_NOW_PERIOD = Duration.ofDays(14);

	static final int HIRING_NOW_LIMIT = 6;

	private final CompanyQueryRepository companies;

	private final Clock clock;

	CompanyController(CompanyQueryRepository companies, Clock clock) {
		this.companies = companies;
		this.clock = clock;
	}

	@GetMapping
	List<CompanySummary> list() {
		return companies.findActive();
	}

	/** The companies with the most early-career postings in the last 14 days. */
	@GetMapping("/hiring-now")
	List<HiringCompany> hiringNow() {
		return companies.findHiringSince(clock.instant().minus(HIRING_NOW_PERIOD), HIRING_NOW_LIMIT);
	}

}
