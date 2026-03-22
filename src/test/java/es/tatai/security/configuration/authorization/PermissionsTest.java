package es.tatai.security.configuration.authorization;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class PermissionsTest {

	@Test
	void when_values_are_given_then_they_can_be_retrieved() {
		Permissions permissions = new Permissions(
			"::subject::",
			"::issuer::",
			"::audience::",
			"::type::",
			new AuthorizationBuilder().build(4)
		);

		assertEquals("::subject::", permissions.getSubject());
		assertEquals("::issuer::", permissions.getIssuer());
		assertEquals("::audience::", permissions.getAudience());
		assertEquals("::type::", permissions.getType());
		assertEquals(new AuthorizationBuilder().build(4), permissions.getAuthorization());
	}

}
