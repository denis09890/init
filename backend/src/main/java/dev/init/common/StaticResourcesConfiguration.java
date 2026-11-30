package dev.init.common;

import java.time.Duration;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Caching of the frontend in the production image. The build names every script and stylesheet after a
 * hash of its content ({@code /assets/index-3f2a1c.js}), so a browser may keep them for a year: a new
 * deploy has new names. Everything else, {@code index.html} included, keeps Spring Security's
 * {@code no-store}, so a new deploy is visible on the next page load.
 */
@Configuration(proxyBeanMethods = false)
class StaticResourcesConfiguration implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/assets/**")
			.addResourceLocations("classpath:/static/assets/")
			.setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());
	}

}
