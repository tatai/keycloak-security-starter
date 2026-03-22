package es.tatai.security.provider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class PermissionsRequestTest {

	@Test
	void given_values_then_return_them() {
		PermissionsRequest request = new PermissionsRequest("::token::");

		assertEquals("::token::", request.getToken());
	}

}
