package es.tatai.security.provider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class PermissionsResponseTest {

	@Test
	void given_values_then_return_them() {
		PermissionsResponse response = new PermissionsResponse()
			.setSubject("::subject::")
			.setIssuer("::issuer::")
			.setAudience("::audience::")
			.setType("::type::")
			.setAuthorization(new AuthorizationResponseBuilder().build(4));

		assertEquals("::subject::", response.getSubject());
		assertEquals("::issuer::", response.getIssuer());
		assertEquals("::audience::", response.getAudience());
		assertEquals("::type::", response.getType());
		assertEquals(new AuthorizationResponseBuilder().build(4), response.getAuthorization());
	}

}
