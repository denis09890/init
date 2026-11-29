package dev.init.tracker;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import dev.init.account.UserAccount;
import dev.init.posting.PostingResponse;
import dev.init.posting.PostingSearchRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** The application tracker of one user. */
@Service
public class ApplicationService {

	/** Enough for a busy application season; it keeps one user's list (and its query) small. */
	static final int MAX_PER_USER = 500;

	private final JobApplicationRepository applications;

	private final PostingSearchRepository postings;

	private final Clock clock;

	ApplicationService(JobApplicationRepository applications, PostingSearchRepository postings, Clock clock) {
		this.applications = applications;
		this.postings = postings;
		this.clock = clock;
	}

	/** Every tracked posting, the most recently changed first. */
	@Transactional(readOnly = true)
	public List<ApplicationResponse> list(UserAccount user) {
		List<JobApplication> tracked = applications.findByUserIdOrderByUpdatedAtDesc(user.getId());
		Map<Long, PostingResponse> byId = postings.findByIds(tracked.stream().map(JobApplication::getPostingId).toList())
			.stream()
			.collect(Collectors.toMap(PostingResponse::id, Function.identity()));
		return tracked.stream()
			.filter(application -> byId.containsKey(application.getPostingId()))
			.map(application -> ApplicationResponse.of(application, byId.get(application.getPostingId())))
			.toList();
	}

	/**
	 * Starts tracking a posting, or changes its status and note.
	 *
	 * @throws ResponseStatusException 404 for an unknown posting, 400 when the list is full
	 */
	@Transactional
	public ApplicationResponse save(UserAccount user, long postingId, ApplicationRequest request) {
		PostingResponse posting = postings.findById(postingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No posting with id " + postingId));
		String note = blankToNull(request.note());
		JobApplication application = applications.findByUserIdAndPostingId(user.getId(), postingId)
			.map(existing -> {
				existing.update(request.status(), note, clock.instant());
				return existing;
			})
			.orElseGet(() -> {
				if (applications.countByUserId(user.getId()) >= MAX_PER_USER) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"You can track at most " + MAX_PER_USER + " postings.");
				}
				return applications.save(new JobApplication(user.getId(), postingId, request.status(), note,
						clock.instant()));
			});
		return ApplicationResponse.of(application, posting);
	}

	/** Stops tracking a posting; false when it was not tracked. */
	@Transactional
	public boolean delete(UserAccount user, long postingId) {
		return applications.findByUserIdAndPostingId(user.getId(), postingId).map(application -> {
			applications.delete(application);
			return true;
		}).orElse(false);
	}

	private static String blankToNull(String text) {
		return text == null || text.isBlank() ? null : text.strip();
	}

}
