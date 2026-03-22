package es.tatai.security.provider;

import es.tatai.security.Builder;

public class PermissionsRequestBuilder extends Builder<PermissionsRequest> {

	@Override
	public PermissionsRequest build(int seed) {
		return new PermissionsRequest("::token-" + seed + "::");
	}

}
