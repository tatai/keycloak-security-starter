package es.tatai.security.provider;

import es.tatai.security.Builder;

import java.util.stream.IntStream;

public class AuthorizationResponseBuilder extends Builder<AuthorizationResponse> {

	@Override
	public AuthorizationResponse build(int seed) {
		return new AuthorizationResponse().setScopes(IntStream.range(0, seed)
			.boxed()
			.map(i -> "::scope-" + i + "::")
			.toList());
	}

}
