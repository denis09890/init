package dev.init.tracker;

/** How far an application got, in the order it usually goes; {@link #REJECTED} can follow any step. */
public enum ApplicationStatus {

	/** Bookmarked, not applied yet. */
	SAVED,

	APPLIED,

	INTERVIEW,

	OFFER,

	REJECTED

}
