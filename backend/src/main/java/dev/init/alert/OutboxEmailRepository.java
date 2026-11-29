package dev.init.alert;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface OutboxEmailRepository extends JpaRepository<OutboxEmail, Long> {

	/** Unsent emails that still have attempts left, oldest first. */
	List<OutboxEmail> findBySentAtIsNullAndAttemptsLessThanOrderByCreatedAtAscIdAsc(int maxAttempts, Limit limit);

	List<OutboxEmail> findByUserId(Long userId);

	/** Sent emails are kept a while for troubleshooting, then removed. */
	@Modifying
	@Query("delete from OutboxEmail e where e.sentAt < :before")
	int deleteSentBefore(Instant before);

}
