package dev.init.alert;

import java.util.List;

import dev.init.classification.Domain;
import dev.init.classification.OpportunityType;
import dev.init.posting.PostingSearchRequest;
import dev.init.source.RemoteType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SavedSearchQueryTests {

	private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();

	private static final Validator VALIDATOR = FACTORY.getValidator();

	@AfterAll
	static void close() {
		FACTORY.close();
	}

	@Test
	void readsEveryFilterOfTheFeed() {
		PostingSearchRequest request = SavedSearchQuery.parse(
				"q=java+developer&domain=SOFTWARE&domain=DATA&type=INTERNSHIP,JUNIOR&company=acme&city=Cluj-Napoca"
						+ "&remote=HYBRID&language=ro&paid=true&earlyCareer=false&romaniaOnly=false&page=3",
				VALIDATOR);

		assertThat(request.q()).isEqualTo("java developer");
		assertThat(request.domain()).containsExactly(Domain.SOFTWARE, Domain.DATA);
		assertThat(request.type()).containsExactly(OpportunityType.INTERNSHIP, OpportunityType.JUNIOR);
		assertThat(request.company()).isEqualTo("acme");
		assertThat(request.city()).isEqualTo("Cluj-Napoca");
		assertThat(request.remote()).isEqualTo(RemoteType.HYBRID);
		assertThat(request.language()).isEqualTo("ro");
		assertThat(request.paid()).isTrue();
		assertThat(request.earlyCareer()).isFalse();
		assertThat(request.romaniaOnly()).isFalse();
		// a saved search always starts on the first page
		assertThat(request.page()).isNull();
	}

	@Test
	void decodesPercentEncodingAndDiacritics() {
		PostingSearchRequest request = SavedSearchQuery.parse("city=Timi%C8%99oara&q=practic%C4%83", VALIDATOR);

		assertThat(request.city()).isEqualTo("Timișoara");
		assertThat(request.q()).isEqualTo("practică");
	}

	@Test
	void anEmptyQueryIsTheDefaultFeed() {
		PostingSearchRequest request = SavedSearchQuery.parse("", VALIDATOR);

		assertThat(request).isEqualTo(PostingSearchRequest.defaults());
	}

	@Test
	void rejectsWhatTheFeedWouldNotAccept() {
		for (String query : List.of("salary=5000", "domain=ASTRONAUT", "remote=SOMETIMES", "paid=yes", "q=a&q=b",
				"q=" + "x".repeat(201), "city=%E0%A4%A")) {
			assertThatIllegalArgumentException().as(query).isThrownBy(() -> SavedSearchQuery.parse(query, VALIDATOR));
		}
	}

	@Test
	void rejectsQueriesThatAreTooLong() {
		assertThatIllegalArgumentException()
			.isThrownBy(() -> SavedSearchQuery.parse("q=a&".repeat(300), VALIDATOR));
	}

}
