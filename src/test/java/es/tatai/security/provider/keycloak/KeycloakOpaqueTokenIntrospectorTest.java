package es.tatai.security.provider.keycloak;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import es.tatai.security.configuration.authorization.Authorization;
import es.tatai.security.configuration.authorization.AuthorizationService;
import es.tatai.security.configuration.authorization.Permissions;
import es.tatai.security.configuration.authorization.PermissionsBuilder;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeycloakOpaqueTokenIntrospectorTest {

	@InjectMocks
	private KeycloakOpaqueTokenIntrospector introspector;

	@Mock
	private AuthorizationService authorizationService;

	@Test
	void given_token_then_request_permissions() {
		when(this.authorizationService.permissions(any())).thenReturn(Optional.of(new PermissionsBuilder().build(7)));

		this.introspector.introspect("::token::");

		verify(this.authorizationService).permissions("::token::");
	}

	@Test
	void given_token_when_permissions_are_not_available_then_throw() {
		when(this.authorizationService.permissions(any())).thenThrow(BadOpaqueTokenException.class);

		assertThrows(BadOpaqueTokenException.class, () -> this.introspector.introspect("::token::"));
	}

	@Test
	void given_token_when_permissions_are_avaliable_then_map_claims() {
		when(this.authorizationService.permissions(any()))
			.thenReturn(Optional.of(
				new Permissions(
					"::subject::",
					"::issuer::",
					"::audience::",
					"::type::",
					new Authorization(Arrays.asList("::scope-1::", "::scope-2::"))
				)
			));

		OAuth2AuthenticatedPrincipal principal = this.introspector.introspect("::token:");

		assertEquals("::subject::", principal.getAttribute("sub"));
		assertEquals("::issuer::", principal.getAttribute("iss"));
		assertEquals("::audience::", principal.getAttribute("aud"));
		assertEquals("::type::", principal.getAttribute("typ"));
		// Didn't find a better way to assert authorities
		assertEquals(
			Arrays.asList("SCOPE_::scope-1::", "SCOPE_::scope-2::"),
			principal.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()
		);
	}

}
