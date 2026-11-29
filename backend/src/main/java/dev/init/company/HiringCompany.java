package dev.init.company;

/**
 * A company that published early-career postings recently.
 *
 * @param newPostings open early-career postings in Romania posted (or, without a date, first seen) in the period
 */
public record HiringCompany(String name, String slug, long newPostings) {

}
