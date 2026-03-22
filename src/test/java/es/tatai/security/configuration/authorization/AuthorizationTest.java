package es.tatai.security.configuration.authorization;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class AuthorizationTest {

	@Test
	void when_values_are_given_then_they_can_be_retrieved() {
		Authorization authorization = new Authorization(Arrays.asList("::scope-1::", "::scope-2::", "::scope-3::"));

		assertEquals(Arrays.asList("::scope-1::", "::scope-2::", "::scope-3::"), authorization.getScopes());
	}

}
