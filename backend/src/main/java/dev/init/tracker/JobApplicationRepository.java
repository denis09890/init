package dev.init.tracker;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

	List<JobApplication> findByUserIdOrderByUpdatedAtDesc(Long userId);

	Optional<JobApplication> findByUserIdAndPostingId(Long userId, Long postingId);

	long countByUserId(Long userId);

}
