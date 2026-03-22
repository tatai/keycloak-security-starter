package es.tatai.security.configuration.authorization;

import java.util.Optional;

public interface AuthorizationService {

	Optional<Permissions> permissions(String token);

}
