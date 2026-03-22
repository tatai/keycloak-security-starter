package es.tatai.security.token;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityTokenTest {

	@Nested
	class GetUserId {

		@InjectMocks
		private SecurityToken securityToken;

		@Mock
		private Authentication authentication;

		@Mock
		private OAuth2AuthenticatedPrincipal principal;

		@BeforeEach
		void setUp() {
			SecurityContext securityContext = mock(SecurityContext.class);
			when(securityContext.getAuthentication()).thenReturn(this.authentication);
			when(this.authentication.getPrincipal()).thenReturn(this.principal);
			SecurityContextHolder.setContext(securityContext);
		}

		@Test
		void given_a_call_to_get_user_id_when_done_then_principal_is_obtained() {
			this.securityToken.getUserId();

			verify(authentication).getPrincipal();
		}

		@Test
		void given_a_call_to_get_user_id_when_principal_is_available_then_subject_is_claimed() {
			this.securityToken.getUserId();

			verify(this.principal).getAttribute("sub");
		}

		@Test
		void given_a_call_to_get_user_id_when_subject_is_available_then_it_is_converted() {
			when(this.principal.getAttribute(any())).thenReturn("3ba1db3a-7677-43f3-9bb9-f5bfb87fcd40");

			Optional<UUID> userId = this.securityToken.getUserId();

			assertTrue(userId.isPresent());
			assertEquals(UUID.fromString("3ba1db3a-7677-43f3-9bb9-f5bfb87fcd40"), userId.get());
		}

		@Test
		void given_a_call_to_get_user_id_when_subject_is_not_available_then_response_is_empty() {
			when(this.principal.getAttribute(any())).thenReturn(null);

			Optional<UUID> userId = this.securityToken.getUserId();

			assertFalse(userId.isPresent());
		}

		@Test
		void given_a_call_to_get_user_id_when_subject_is_not_a_string_then_it_is_not_available() {
			when(this.principal.getAttribute(any())).thenReturn(4L);

			Optional<UUID> userId = this.securityToken.getUserId();

			assertFalse(userId.isPresent());
		}

		@Test
		void given_a_call_to_get_user_id_when_subject_is_not_a_string_formatted_as_uuid_then_it_is_not_available() {
			when(this.principal.getAttribute(any())).thenReturn("::user-id::");

			Optional<UUID> userId = this.securityToken.getUserId();

			assertFalse(userId.isPresent());
		}

	}

	@Nested
	class GetSubject {

		@InjectMocks
		private SecurityToken securityToken;

		@Mock
		private Authentication authentication;

		@Mock
		private OAuth2AuthenticatedPrincipal principal;

		@BeforeEach
		void setUp() {
			SecurityContext securityContext = mock(SecurityContext.class);
			when(securityContext.getAuthentication()).thenReturn(this.authentication);
			when(this.authentication.getPrincipal()).thenReturn(this.principal);
			SecurityContextHolder.setContext(securityContext);
		}

		@Test
		void given_subject_request_then_load_principal() {
			this.securityToken.getSubject();

			verify(this.authentication).getPrincipal();
		}

		@Test
		void given_subject_request_when_principal_is_available_then_load_subject_claim() {
			this.securityToken.getSubject();

			verify(this.principal).getAttribute("sub");
		}

		@Test
		void given_subject_request_when_subject_is_available_then_return_it() {
			when(this.principal.getAttribute(any())).thenReturn("::subject::");

			Optional<String> subject = this.securityToken.getSubject();

			assertEquals(Optional.of("::subject::"), subject);
		}

		@Test
		void given_subject_request_when_subject_is_not_available_then_response_is_empty() {
			when(this.principal.getAttribute(any())).thenReturn(null);

			Optional<String> subject = this.securityToken.getSubject();

			assertEquals(Optional.empty(), subject);
		}

		@Test
		void given_subject_request_when_subject_is_not_a_string_then_it_is_not_available() {
			when(this.principal.getAttribute(any())).thenReturn(2L);

			Optional<String> subject = this.securityToken.getSubject();

			assertEquals(Optional.empty(), subject);
		}

	}

	@Nested
	class HasScope {

		@InjectMocks
		private SecurityToken securityToken;

		@Mock
		private Authentication authentication;

		@Mock
		private OAuth2AuthenticatedPrincipal principal;

		@BeforeEach
		void setUp() {
			SecurityContext securityContext = mock(SecurityContext.class);
			when(securityContext.getAuthentication()).thenReturn(this.authentication);
			when(this.authentication.getPrincipal()).thenReturn(this.principal);
			SecurityContextHolder.setContext(securityContext);
		}

		@Test
		void given_a_has_scope_call_when_principal_has_scope_then_returns_true() {
			when(this.principal.getAuthorities())
				.thenReturn((Collection)AuthorityUtils.createAuthorityList("SCOPE_::scope-1::", "SCOPE_::scope-2::"));

			assertTrue(this.securityToken.hasScope("::scope-1::"));
		}

		@Test
		void given_a_has_scope_call_when_principal_does_not_have_the_scope_then_returns_false() {
			when(this.principal.getAuthorities())
				.thenReturn((Collection)AuthorityUtils.createAuthorityList("SCOPE_::scope-1::", "SCOPE_::scope-2::"));

			assertFalse(this.securityToken.hasScope("::scope-3::"));
		}

		@Test
		void given_a_has_scope_call_when_principal_has_the_scope_but_without_the_prefix_then_returns_false() {
			when(this.principal.getAuthorities())
				.thenReturn((Collection)AuthorityUtils.createAuthorityList(
					"::scope-1::",
					"::scope-2::",
					"::scope-3::"
				));

			assertFalse(this.securityToken.hasScope("::scope-2::"));
		}
	}

}
