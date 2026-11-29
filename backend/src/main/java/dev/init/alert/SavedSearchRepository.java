package dev.init.alert;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedSearchRepository extends JpaRepository<SavedSearch, Long> {

	List<SavedSearch> findByUserIdOrderByCreatedAtAscIdAsc(Long userId);

	Optional<SavedSearch> findByIdAndUserId(Long id, Long userId);

	long countByUserId(Long userId);

	/** Searches with alerts whose last alert was at or before the given time. */
	List<SavedSearch> findByEmailAlertsTrueAndLastAlertedAtLessThanEqualOrderByUserIdAscIdAsc(Instant dueBefore);

}
