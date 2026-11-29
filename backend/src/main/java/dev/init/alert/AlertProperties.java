package dev.init.alert;

import java.time.Duration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Email alerts for saved searches (docs/adr/0010-email-alerts-through-an-outbox.md). Off unless
 * {@code enabled} is true and a Brevo API key and a verified sender address are set.
 *
 * @param enabled whether the digest and sending jobs run
 * @param brevoApiKey from {@code BREVO_API_KEY}; never committed
 * @param brevoUrl Brevo's transactional email endpoint
 * @param senderEmail a sender address verified in Brevo, from {@code ALERTS_SENDER_EMAIL}
 * @param senderName shown as the sender
 * @param publicBaseUrl where the links in the emails point, e.g. {@code https://init-yddc.onrender.com}
 * @param digestInterval how often a saved search can be announced; its user gets at most one email per interval for it
 * @param sendInterval time between two passes (queue what is due, send the outbox)
 * @param maxPostingsPerSearch new postings listed per saved search in one email
 * @param maxAttempts sending attempts before an email is given up
 * @param timeout connect and read timeout of the Brevo call
 */
@ConfigurationProperties(prefix = "init.alerts")
@Validated
public record AlertProperties(
		@DefaultValue("false") boolean enabled,
		String brevoApiKey,
		@DefaultValue("https://api.brevo.com/v3/smtp/email") String brevoUrl,
		String senderEmail,
		@DefaultValue("Init") String senderName,
		@DefaultValue("http://localhost:5173") String publicBaseUrl,
		@DefaultValue("PT24H") Duration digestInterval,
		@DefaultValue("PT5M") Duration sendInterval,
		@DefaultValue("10") @Min(1) @Max(50) int maxPostingsPerSearch,
		@DefaultValue("5") @Min(1) int maxAttempts,
		@DefaultValue("PT20S") Duration timeout) {

	/** Enabled, with a key and a sender. */
	public boolean isActive() {
		return enabled && hasText(brevoApiKey) && hasText(senderEmail);
	}

	/** The base URL without a trailing slash. */
	String baseUrl() {
		return publicBaseUrl.endsWith("/") ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1) : publicBaseUrl;
	}

	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}

}
