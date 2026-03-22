package es.tatai.security.provider.keycloak;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestClient;
import es.tatai.security.configuration.authorization.Authorization;
import es.tatai.security.configuration.authorization.AuthorizationService;
import es.tatai.security.configuration.authorization.Permissions;
import es.tatai.security.provider.PermissionsRequest;
import es.tatai.security.provider.PermissionsResponse;

import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
public class KeycloakAuthorizationService implements AuthorizationService {

	private final RestClient client;
	private final String permissionsPath;

	@Override
	public Optional<Permissions> permissions(String token) {
		PermissionsResponse permissions;
		try {
			permissions = this.requestPermissions(token);
		} catch(UnauthorizedException e) {
			log.debug(e.getMessage());
			return Optional.empty();
		}

		return Optional.of(
			new Permissions(
				permissions.getSubject(),
				permissions.getIssuer(),
				permissions.getAudience(),
				permissions.getType(),
				new Authorization(permissions.getAuthorization().getScopes())
			)
		);
	}

	private PermissionsResponse requestPermissions(String token) {
		return this.client.post()
			.uri(this.permissionsPath)
			.contentType(MediaType.APPLICATION_JSON)
			.body(new PermissionsRequest(token))
			.retrieve()
			.onStatus(
				HttpStatusCode::is4xxClientError, (HttpRequest request, ClientHttpResponse errorResponse) -> {
					throw new UnauthorizedException(
						"Keycloak returned error "
							.concat(String.valueOf(errorResponse.getStatusCode().value()))
							.concat(" with message ")
							.concat(errorResponse.getStatusText()));
				}
			)
			.body(PermissionsResponse.class);
	}
}
