package es.tatai.security.provider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class AuthorizationResponseTest {

	@Test
	void given_values_then_return_them() {
		AuthorizationResponse response = new AuthorizationResponse()
			.setScopes(Arrays.asList("::scope-1::", "::scope-2::"));

		assertEquals(Arrays.asList("::scope-1::", "::scope-2::"), response.getScopes());
	}

}
