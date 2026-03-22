package es.tatai.security.configuration.authorization;

import es.tatai.security.Builder;

public class PermissionsBuilder extends Builder<Permissions> {

	@Override
	public Permissions build(int seed) {
		return new Permissions(
			"::subject-" + seed + "::",
			"::issuer-" + seed + "::",
			"::audience-" + seed + "::",
			"::type-" + seed + "::",
			new AuthorizationBuilder().build(seed)
		);
	}

}
