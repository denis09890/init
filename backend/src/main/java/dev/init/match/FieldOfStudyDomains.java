package dev.init.match;

import java.text.Normalizer;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import dev.init.classification.Domain;

/**
 * The domains a field of study usually leads to, from the words people write ("Computer Science",
 * "Automatică și Calculatoare", "Economie", "Drept"). English and Romanian, diacritics ignored. A word
 * matches when it starts with a keyword ("informatica" starts with "informatic"); keywords with a space
 * must appear as written.
 */
final class FieldOfStudyDomains {

	private static final Map<String, Set<Domain>> KEYWORDS = keywords();

	private FieldOfStudyDomains() {
	}

	static Set<Domain> of(String fieldOfStudy) {
		if (fieldOfStudy == null || fieldOfStudy.isBlank()) {
			return Set.of();
		}
		String text = normalize(fieldOfStudy);
		List<String> words = List.of(text.split(" "));
		Set<Domain> domains = EnumSet.noneOf(Domain.class);
		KEYWORDS.forEach((keyword, mapped) -> {
			boolean matches = keyword.contains(" ") ? (" " + text + " ").contains(" " + keyword + " ")
					: words.stream().anyMatch(word -> word.startsWith(keyword));
			if (matches) {
				domains.addAll(mapped);
			}
		});
		return domains;
	}

	static String normalize(String text) {
		String decomposed = Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
		return decomposed.replaceAll("\\p{M}+", "").replaceAll("[^a-z0-9]+", " ").strip();
	}

	private static Map<String, Set<Domain>> keywords() {
		Map<String, Set<Domain>> keywords = new LinkedHashMap<>();
		for (String keyword : List.of("computer", "informatic", "calculatoare", "software", "cibernetic",
				"automatic", "automatica")) {
			keywords.put(keyword, EnumSet.of(Domain.SOFTWARE, Domain.DATA));
		}
		for (String keyword : List.of("data", "statistic", "mathemat", "matematic")) {
			keywords.put(keyword, EnumSet.of(Domain.DATA));
		}
		for (String keyword : List.of("engineer", "inginer", "mechanic", "mecanic", "electr", "automotive",
				"industrial", "energ", "construct", "mecatronic", "mechatronic")) {
			keywords.put(keyword, EnumSet.of(Domain.ENGINEERING));
		}
		for (String keyword : List.of("econom", "financ", "finant", "account", "contab", "banking", "actuar")) {
			keywords.put(keyword, EnumSet.of(Domain.FINANCE));
		}
		for (String keyword : List.of("marketing", "communicat", "comunicare", "jurnalism", "journalism", "media")) {
			keywords.put(keyword, EnumSet.of(Domain.MARKETING));
		}
		for (String keyword : List.of("business", "afaceri", "commerce", "comert")) {
			keywords.put(keyword, EnumSet.of(Domain.SALES, Domain.OPERATIONS));
		}
		for (String keyword : List.of("psycholog", "psiholog", "human resources", "resurse umane", "sociolog")) {
			keywords.put(keyword, EnumSet.of(Domain.HR));
		}
		for (String keyword : List.of("law", "drept", "juridic", "legal")) {
			keywords.put(keyword, EnumSet.of(Domain.LEGAL));
		}
		for (String keyword : List.of("design", "arhitectur", "architectur", "arte")) {
			keywords.put(keyword, EnumSet.of(Domain.DESIGN));
		}
		for (String keyword : List.of("logistic", "management", "supply", "transport")) {
			keywords.put(keyword, EnumSet.of(Domain.OPERATIONS));
		}
		for (String keyword : List.of("phd", "doctorat", "research", "cercetare", "physic", "fizic", "chemi",
				"chimi", "biolog")) {
			keywords.put(keyword, EnumSet.of(Domain.RESEARCH));
		}
		for (String keyword : List.of("language", "limbi", "philolog", "filolog", "translat", "traduc")) {
			keywords.put(keyword, EnumSet.of(Domain.CUSTOMER_SUPPORT));
		}
		return keywords;
	}

}
