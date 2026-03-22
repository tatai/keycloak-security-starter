package es.tatai.security.configuration;

import es.tatai.security.configuration.authorization.AuthorizationService;
import es.tatai.security.configuration.cors.BaseCorsConfigurationSourceConfigurer;
import es.tatai.security.configuration.cors.CorsConfigurationSourceConfigurer;
import es.tatai.security.configuration.cors.CorsProperties;
import es.tatai.security.configuration.url.PermitAllUrlSecurityConfigurer;
import es.tatai.security.configuration.url.UrlSecurityConfigurer;
import es.tatai.security.provider.keycloak.KeycloakOpaqueTokenIntrospector;
import es.tatai.security.token.SecurityToken;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(CorsProperties.class)
public class AutoConfiguration {

	@Bean
	@Order(SecurityProperties.BASIC_AUTH_ORDER - 10)
	public SecurityFilterChain securityStarterRequestSecurity(
		UrlSecurityConfigurer urlSecurityConfigurer,
		CorsConfigurationSourceConfigurer corsConfigurationSourceConfigurer,
		OpaqueTokenIntrospector opaqueTokenIntrospector,
		HttpSecurity http
	) throws Exception {
		return new RequestSecurityFilterChain(
			corsConfigurationSourceConfigurer,
			urlSecurityConfigurer,
			opaqueTokenIntrospector
		).filterChain(http);
	}

	@Bean
	@ConditionalOnMissingBean(UrlSecurityConfigurer.class)
	public UrlSecurityConfigurer securityStarterUrlSecurityConfigurer() {
		return new PermitAllUrlSecurityConfigurer();
	}

	@Bean
	@ConditionalOnMissingBean(CorsConfigurationSourceConfigurer.class)
	public CorsConfigurationSourceConfigurer securityStarterCorsConfigurationSourceConfigurer(CorsProperties corsProperties) {
		return new BaseCorsConfigurationSourceConfigurer(corsProperties);
	}

	@Bean
	@ConditionalOnMissingBean(SecurityToken.class)
	public SecurityToken securityStarterSecurityToken() {
		return new SecurityToken();
	}

	@Bean
	@ConditionalOnMissingBean(OpaqueTokenIntrospector.class)
	public OpaqueTokenIntrospector keycloakOpaqueTokenIntrospector(AuthorizationService authorizationService) {
		return new KeycloakOpaqueTokenIntrospector(authorizationService);
	}

}
