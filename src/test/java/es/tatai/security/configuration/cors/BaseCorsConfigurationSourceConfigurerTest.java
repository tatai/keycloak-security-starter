package es.tatai.security.configuration.cors;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BaseCorsConfigurationSourceConfigurerTest {

	private static CorsConfiguration corsConfiguration(CorsProperties properties) {
		UrlBasedCorsConfigurationSource source = (UrlBasedCorsConfigurationSource)
			new BaseCorsConfigurationSourceConfigurer(properties).configure();
		return source.getCorsConfigurations().get("/**");
	}

	@Nested
	class WithDefaultProperties {

		private final CorsConfiguration configuration = corsConfiguration(new CorsProperties());

		@Test
		void given_default_properties_when_configured_then_allowed_origins_is_wildcard() {
			assertEquals(List.of("*"), configuration.getAllowedOrigins());
		}

		@Test
		void given_default_properties_when_configured_then_allowed_methods_contains_common_verbs() {
			assertEquals(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"), configuration.getAllowedMethods());
		}

		@Test
		void given_default_properties_when_configured_then_allowed_headers_are_set() {
			assertEquals(
				List.of("Accept", "Content-Length", "Content-Type", "Authorization"),
				configuration.getAllowedHeaders()
			);
		}

		@Test
		void given_default_properties_when_configured_then_max_age_is_3600_seconds() {
			assertEquals(3600L, configuration.getMaxAge());
		}
	}

	@Nested
	class WithCustomProperties {

		@Test
		void given_custom_origins_when_configured_then_allowed_origins_reflects_custom_value() {
			CorsProperties properties = new CorsProperties();
			properties.setAllowedOrigins(List.of("https://example.com"));

			assertEquals(List.of("https://example.com"), corsConfiguration(properties).getAllowedOrigins());
		}

		@Test
		void given_custom_methods_when_configured_then_allowed_methods_reflects_custom_value() {
			CorsProperties properties = new CorsProperties();
			properties.setAllowedMethods(List.of("GET", "POST"));

			assertEquals(List.of("GET", "POST"), corsConfiguration(properties).getAllowedMethods());
		}

		@Test
		void given_custom_max_age_when_configured_then_max_age_is_converted_to_duration() {
			CorsProperties properties = new CorsProperties();
			properties.setMaxAge(7200);

			assertEquals(7200L, corsConfiguration(properties).getMaxAge());
		}
	}

}
