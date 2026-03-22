package es.tatai.security.configuration.authorization;

import es.tatai.security.Builder;

import java.util.stream.IntStream;

public class AuthorizationBuilder extends Builder<Authorization> {

	@Override
	public Authorization build(int seed) {
		return new Authorization(IntStream.range(1, seed + 1).boxed().map(i -> "::scope-" + i + "::").toList());
	}

}
