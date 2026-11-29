package dev.init.alert;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Every {@code init.alerts.send-interval}: queues the alert emails that are due, then sends the
 * outbox. Only when {@code init.alerts.enabled=true}.
 */
@Component
@EnableScheduling
@ConditionalOnProperty(prefix = "init.alerts", name = "enabled", havingValue = "true")
class AlertScheduler {

	private static final Logger log = LoggerFactory.getLogger(AlertScheduler.class);

	private final AlertDigest digest;

	private final OutboxDispatcher dispatcher;

	private final AlertProperties properties;

	AlertScheduler(AlertDigest digest, OutboxDispatcher dispatcher, AlertProperties properties) {
		this.digest = digest;
		this.dispatcher = dispatcher;
		this.properties = properties;
		if (!properties.isActive()) {
			log.warn("Alerts are enabled but BREVO_API_KEY or ALERTS_SENDER_EMAIL is missing: no email will be sent");
		}
	}

	@Scheduled(fixedDelayString = "${init.alerts.send-interval:PT5M}", initialDelayString = "PT2M")
	void run() {
		if (!properties.isActive()) {
			return;
		}
		try {
			digest.run(false);
			dispatcher.run();
		}
		catch (RuntimeException ex) {
			log.error("Alert pass failed", ex);
		}
	}

}
