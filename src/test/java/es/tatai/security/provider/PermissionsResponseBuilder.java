package es.tatai.security.provider;

import es.tatai.security.Builder;

public class PermissionsResponseBuilder extends Builder<PermissionsResponse> {

	@Override
	public PermissionsResponse build(int seed) {
		return new PermissionsResponse()
			.setSubject("::subject-" + seed + "::")
			.setIssuer("::issuer-" + seed + "::")
			.setAudience("::audience-" + seed + "::")
			.setType("::type-" + seed + "::")
			.setAuthorization(new AuthorizationResponseBuilder().build(seed));
	}

}
