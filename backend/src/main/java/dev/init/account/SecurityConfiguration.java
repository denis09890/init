package dev.init.account;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

/**
 * Everything public stays public; only {@code /api/me} needs a signed-in user. Sign-in goes through
 * GitHub or Google ({@code /oauth2/authorization/github}), and the session lives in an HttpOnly
 * cookie. CSRF protection uses Spring Security's single-page-application setup: the token comes in
 * the {@code XSRF-TOKEN} cookie and goes back in the {@code X-XSRF-TOKEN} header. The dev-only admin
 * endpoints are left out of it so they can still be called from a terminal; they do not exist in
 * other profiles.
 */
@Configuration
class SecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, AuthProperties auth) throws Exception {
		http.authorizeHttpRequests(requests -> requests.requestMatchers("/api/me", "/api/me/**")
			.authenticated()
			.anyRequest()
			.permitAll());
		http.csrf(csrf -> {
			csrf.spa();
			csrf.ignoringRequestMatchers("/api/admin/**");
		});
		// an API answers 401 instead of redirecting to a login page
		http.exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
		http.logout(logout -> logout.logoutUrl("/api/logout")
			.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()));
		List<ClientRegistration> registrations = auth.registrations();
		if (!registrations.isEmpty()) {
			http.oauth2Login(login -> login
				.clientRegistrationRepository(new InMemoryClientRegistrationRepository(registrations))
				// the page remembers where the user started signing in (sessionStorage) and goes back there
				.defaultSuccessUrl("/", true));
		}
		return http.build();
	}

}
