package dev.init.account;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A person who signed in with GitHub or Google, and the profile they chose to fill in. Identified by
 * the provider's own user id; Init stores no password.
 */
@Entity
@Table(name = "users")
public class UserAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private AuthProvider provider;

	@Column(nullable = false, length = 100)
	private String providerUserId;

	@Column(length = 200)
	private String displayName;

	@Column(length = 320)
	private String email;

	@Column(length = 100)
	private String fieldOfStudy;

	private Integer studyYear;

	@JdbcTypeCode(SqlTypes.ARRAY)
	@Column(nullable = false)
	private List<String> skills = new ArrayList<>();

	@JdbcTypeCode(SqlTypes.ARRAY)
	@Column(nullable = false)
	private List<String> cities = new ArrayList<>();

	/** {@code en} or {@code ro}; see {@link #LANGUAGES}. */
	@Column(nullable = false, length = 2)
	private String language = "en";

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected UserAccount() {
		// for JPA
	}

	public UserAccount(AuthProvider provider, String providerUserId, String displayName, String email) {
		this.provider = Objects.requireNonNull(provider, "provider");
		this.providerUserId = Objects.requireNonNull(providerUserId, "providerUserId");
		this.displayName = displayName;
		this.email = email;
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

	/** Replaces the profile; every field is optional. */
	public void updateProfile(String fieldOfStudy, Integer studyYear, List<String> skills, List<String> cities) {
		this.fieldOfStudy = fieldOfStudy;
		this.studyYear = studyYear;
		this.skills = new ArrayList<>(Objects.requireNonNull(skills, "skills"));
		this.cities = new ArrayList<>(Objects.requireNonNull(cities, "cities"));
	}

	/** The languages Init is written in. */
	public static final List<String> LANGUAGES = List.of("en", "ro");

	public void changeLanguage(String language) {
		if (!LANGUAGES.contains(language)) {
			throw new IllegalArgumentException("Unknown language: " + language);
		}
		this.language = language;
	}

	@PreUpdate
	void onUpdate() {
		this.updatedAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public AuthProvider getProvider() {
		return provider;
	}

	public String getProviderUserId() {
		return providerUserId;
	}

	public String getDisplayName() {
		return displayName;
	}

	public String getEmail() {
		return email;
	}

	public String getFieldOfStudy() {
		return fieldOfStudy;
	}

	public Integer getStudyYear() {
		return studyYear;
	}

	public List<String> getSkills() {
		return List.copyOf(skills);
	}

	public List<String> getCities() {
		return List.copyOf(cities);
	}

	public String getLanguage() {
		return language;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
