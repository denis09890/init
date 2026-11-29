package dev.init.match;

import dev.init.classification.Domain;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FieldOfStudyDomainsTests {

	@Test
	void readsEnglishAndRomanianFieldsOfStudy() {
		assertThat(FieldOfStudyDomains.of("Computer Science")).contains(Domain.SOFTWARE, Domain.DATA);
		assertThat(FieldOfStudyDomains.of("Automatică și Calculatoare")).contains(Domain.SOFTWARE);
		assertThat(FieldOfStudyDomains.of("Facultatea de Drept")).containsExactly(Domain.LEGAL);
		assertThat(FieldOfStudyDomains.of("Economie și Finanțe")).containsExactly(Domain.FINANCE);
		assertThat(FieldOfStudyDomains.of("Inginerie Mecanică")).containsExactly(Domain.ENGINEERING);
		assertThat(FieldOfStudyDomains.of("Resurse umane")).containsExactly(Domain.HR);
	}

	@Test
	void wordsMustStartWithTheKeyword() {
		assertThat(FieldOfStudyDomains.of("Multimedia")).doesNotContain(Domain.MARKETING);
		assertThat(FieldOfStudyDomains.of("Smart cities")).isEmpty();
	}

	@Test
	void anEmptyFieldMeansNothing() {
		assertThat(FieldOfStudyDomains.of(null)).isEmpty();
		assertThat(FieldOfStudyDomains.of("  ")).isEmpty();
	}

}
