package es.tatai.security.provider.keycloak;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionAuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import es.tatai.security.configuration.authorization.AuthorizationService;
import es.tatai.security.configuration.authorization.Permissions;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class KeycloakOpaqueTokenIntrospector implements OpaqueTokenIntrospector {

	private final AuthorizationService authorizationService;

	public KeycloakOpaqueTokenIntrospector(AuthorizationService authorizationService) {
		this.authorizationService = authorizationService;
	}

	@Override
	public OAuth2AuthenticatedPrincipal introspect(String token) {
		Optional<Permissions> response = this.authorizationService.permissions(token);

		if(response.isEmpty()) {
			throw new BadOpaqueTokenException("Provided token isn't active");
		}

		Permissions permissions = response.get();
		return new OAuth2IntrospectionAuthenticatedPrincipal(
			Map.of(
				"sub",
				permissions.getSubject(),
				"iss",
				permissions.getIssuer(),
				"aud",
				permissions.getAudience(),
				"typ",
				permissions.getType()
			),
			permissions.getAuthorization().getScopes()
				.stream()
				.map("SCOPE_"::concat)
				.map(SimpleGrantedAuthority::new)
				.collect(Collectors.toList())
		);
	}

}
