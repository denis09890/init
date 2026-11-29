package dev.init.common;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * In the production image the frontend is served by Spring Boot as static files. Its routes exist only
 * in the browser (React Router), so a page that is reloaded or opened from a link, such as
 * {@code /postings/42}, has to return {@code index.html} and let the frontend take over. Paths with a
 * dot are files ({@code /assets/app.js}) and paths under {@code /api} are the REST API, so neither is
 * matched here. In development the Vite server does this and these routes are not used.
 */
@Controller
class FrontendRoutesController {

	@GetMapping({ "/postings/{id}", "/{page:[^.]+}" })
	String frontend() {
		return "forward:/index.html";
	}

}
