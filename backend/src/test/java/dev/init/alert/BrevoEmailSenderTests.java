package dev.init.alert;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class BrevoEmailSenderTests {

	private static final String URL = "https://api.brevo.test/v3/smtp/email";

	private final RestClient.Builder builder = RestClient.builder();

	private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

	private final BrevoEmailSender sender = new BrevoEmailSender(properties(), builder.build(), JsonMapper.builder().build());

	@Test
	void sendsTheEmailWithTheApiKeyAndAVerifiedSender() {
		server.expect(requestTo(URL))
			.andExpect(method(HttpMethod.POST))
			.andExpect(header("api-key", "test-key"))
			.andExpect(jsonPath("$.sender.email").value("alerts@example.com"))
			.andExpect(jsonPath("$.sender.name").value("Init"))
			.andExpect(jsonPath("$.to[0].email").value("ana@example.com"))
			.andExpect(jsonPath("$.subject").value("2 new postings"))
			.andExpect(jsonPath("$.htmlContent").value("<p>Hi</p>"))
			.andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON)
				.body("{\"messageId\": \"<201798300811.5787683@relay.domain.com>\"}"));

		sender.send("ana@example.com", "2 new postings", "<p>Hi</p>");

		server.verify();
	}

	@Test
	void aRefusalIsAnError() {
		server.expect(requestTo(URL))
			.andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON)
				.body("{\"code\": \"invalid_parameter\", \"message\": \"sender not valid\"}"));

		assertThatExceptionOfType(RestClientException.class)
			.isThrownBy(() -> sender.send("ana@example.com", "Subject", "<p>Hi</p>"));
	}

	private static AlertProperties properties() {
		return new AlertProperties(true, "test-key", URL, "alerts@example.com", "Init", "https://init.example",
				Duration.ofHours(24), Duration.ofMinutes(5), 10, 5, Duration.ofSeconds(5));
	}

}
