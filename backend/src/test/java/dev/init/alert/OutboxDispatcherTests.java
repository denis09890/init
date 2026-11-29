package dev.init.alert;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Limit;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxDispatcherTests {

	private static final Instant NOW = Instant.parse("2026-11-29T08:00:00Z");

	private final OutboxEmailRepository outbox = mock(OutboxEmailRepository.class);

	private final BrevoEmailSender sender = mock(BrevoEmailSender.class);

	@Test
	void sendsEachEmailAndMarksItSentOrFailedOnItsOwn() {
		OutboxEmail ok = new OutboxEmail(1, "ana@example.com", "S1", "<p>1</p>", NOW);
		OutboxEmail bad = new OutboxEmail(2, "bob@example.com", "S2", "<p>2</p>", NOW);
		when(outbox.findBySentAtIsNullAndAttemptsLessThanOrderByCreatedAtAscIdAsc(eq(5), any(Limit.class)))
			.thenReturn(List.of(bad, ok));
		doThrow(new RestClientException("400 invalid_parameter")).when(sender).send("bob@example.com", "S2", "<p>2</p>");

		int sent = dispatcher(true).run();

		assertThat(sent).isEqualTo(1);
		assertThat(ok.getSentAt()).isEqualTo(NOW);
		assertThat(bad.getSentAt()).isNull();
		assertThat(bad.getAttempts()).isEqualTo(1);
		assertThat(bad.getLastError()).isEqualTo("400 invalid_parameter");
		verify(outbox).deleteSentBefore(NOW.minus(OutboxDispatcher.KEEP_SENT));
	}

	@Test
	void sendsNothingWhenAlertsAreNotConfigured() {
		assertThat(dispatcher(false).run()).isZero();

		verify(outbox, never()).findBySentAtIsNullAndAttemptsLessThanOrderByCreatedAtAscIdAsc(anyInt(), any(Limit.class));
	}

	private OutboxDispatcher dispatcher(boolean active) {
		AlertProperties properties = new AlertProperties(active, active ? "key" : null, "https://api.brevo.test",
				"alerts@example.com", "Init", "https://init.example", Duration.ofHours(24), Duration.ofMinutes(5), 10, 5,
				Duration.ofSeconds(5));
		return new OutboxDispatcher(outbox, sender, properties, Clock.fixed(NOW, ZoneOffset.UTC));
	}

}
