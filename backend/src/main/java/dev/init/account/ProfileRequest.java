package dev.init.account;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The profile a user edits. Every field is optional.
 *
 * @param studyYear 1-6 (bachelor and master years), null when not a student or not said
 * @param skills names from the skills vocabulary ({@code GET /api/skills})
 * @param cities preferred cities, as the user writes them
 */
public record ProfileRequest(
		@Size(max = 100) String fieldOfStudy,
		@Min(1) @Max(6) Integer studyYear,
		@Size(max = 30) List<@NotBlank String> skills,
		@Size(max = 10) List<@NotBlank @Size(max = 60) String> cities) {

	public ProfileRequest {
		skills = skills == null ? List.of() : List.copyOf(skills);
		cities = cities == null ? List.of() : List.copyOf(cities);
	}

}
