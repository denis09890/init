package dev.init.alert;

import java.net.http.HttpClient;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

/**
 * Sends an email through Brevo's transactional email API: {@code POST /v3/smtp/email} with the
 * {@code api-key} header, answered with 201 and a {@code messageId}. An HTTP API rather than SMTP,
 * because the hosting's free plan blocks outgoing SMTP.
 *
 * @see <a href="https://developers.brevo.com/reference/sendtransacemail">Brevo: send a transactional email</a>
 */
@Component
class BrevoEmailSender {

	private final AlertProperties properties;

	private final RestClient restClient;

	private final ObjectMapper mapper;

	@Autowired
	BrevoEmailSender(AlertProperties properties, ObjectMapper mapper) {
		this(properties, RestClient.builder().requestFactory(requestFactory(properties)).build(), mapper);
	}

	BrevoEmailSender(AlertProperties properties, RestClient restClient, ObjectMapper mapper) {
		this.properties = properties;
		this.restClient = restClient;
		this.mapper = mapper;
	}

	/**
	 * @throws org.springframework.web.client.RestClientException when Brevo refuses the email or cannot be reached
	 */
	void send(String recipient, String subject, String html) {
		Map<String, Object> body = Map.of(
				"sender", Map.of("name", properties.senderName(), "email", properties.senderEmail()),
				"to", List.of(Map.of("email", recipient)),
				"subject", subject,
				"htmlContent", html,
				"tags", List.of("saved-search-alert"));
		restClient.post()
			.uri(properties.brevoUrl())
			.contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.header("api-key", properties.brevoApiKey())
			.body(mapper.writeValueAsString(body))
			.retrieve()
			.toBodilessEntity();
	}

	private static JdkClientHttpRequestFactory requestFactory(AlertProperties properties) {
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(properties.timeout()).build());
		factory.setReadTimeout(properties.timeout());
		return factory;
	}

}
