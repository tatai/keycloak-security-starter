package es.tatai.security.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;
import es.tatai.security.configuration.cors.CorsConfigurationSourceConfigurer;
import es.tatai.security.configuration.url.UrlSecurityConfigurer;

@RequiredArgsConstructor
public class RequestSecurityFilterChain {

	private final CorsConfigurationSourceConfigurer corsConfigurationSourceConfigurer;
	private final UrlSecurityConfigurer urlSecurityConfigurer;
	private final OpaqueTokenIntrospector opaqueTokenIntrospector;

	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		return http
			.securityMatcher("/**")
			.csrf(AbstractHttpConfigurer::disable)
			.cors(configurer -> configurer.configurationSource(corsConfigurationSourceConfigurer.configure()))
			.sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(this.urlSecurityConfigurer::configure)
			.oauth2ResourceServer(
				configurer -> configurer.opaqueToken(
					opaqueTokenConfigurer -> opaqueTokenConfigurer
						.introspector(this.opaqueTokenIntrospector)
				))
			.build();
	}

}
