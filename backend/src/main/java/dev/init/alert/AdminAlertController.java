package dev.init.alert;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Runs a digest and an outbox pass by hand ({@code dev} profile only), to try the alerts without
 * waiting a day. Nothing is sent unless the alerts are configured.
 */
@RestController
@Profile("dev")
@RequestMapping("/api/admin/alerts")
class AdminAlertController {

	private final AlertDigest digest;

	private final OutboxDispatcher dispatcher;

	private final AlertProperties properties;

	AdminAlertController(AlertDigest digest, OutboxDispatcher dispatcher, AlertProperties properties) {
		this.digest = digest;
		this.dispatcher = dispatcher;
		this.properties = properties;
	}

	/**
	 * {@code active} says whether sending is configured (enabled, key and sender set); without it the
	 * emails are queued but not sent.
	 */
	@PostMapping("/run")
	Map<String, Object> run() {
		int queued = digest.run(true);
		return Map.of("queued", queued, "sent", dispatcher.run(), "active", properties.isActive(), "enabled",
				properties.enabled(), "apiKeySet", properties.brevoApiKey() != null && !properties.brevoApiKey().isBlank(),
				"senderSet", properties.senderEmail() != null && !properties.senderEmail().isBlank());
	}

}
