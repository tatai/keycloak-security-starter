package es.tatai.security.token;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import static java.util.Objects.nonNull;

public class SecurityToken {

	private static final String USER_ID_CLAIM = "sub";
	private static final Pattern UUID_PATTERN = Pattern.compile("([a-f0-9]{8}(-[a-f0-9]{4}){4}[a-f0-9]{8})");

	public Optional<UUID> getUserId() {
		return this.getSubject()
			.filter(this::isValidUuidString)
			.map(this::convertToUuid);
	}

	public Optional<String> getSubject() {
		return Optional.ofNullable(this.getPrincipal())
			.map(this::loadUserId)
			.filter(this::isValidString)
			.map(this::convertToString);
	}

	public boolean hasScope(String scope) {
		String match = "SCOPE_".concat(scope);
		return this.getPrincipal()
			.getAuthorities()
			.stream()
			.map(GrantedAuthority::getAuthority)
			.anyMatch(match::equals);
	}

	private OAuth2AuthenticatedPrincipal getPrincipal() {
		return (OAuth2AuthenticatedPrincipal)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
	}

	private Object loadUserId(OAuth2AuthenticatedPrincipal principal) {
		return principal.getAttribute(USER_ID_CLAIM);
	}

	private UUID convertToUuid(Object value) {
		return UUID.fromString((String)value);
	}

	private String convertToString(Object value) {
		return (String)value;
	}

	private boolean isValidUuidString(String value) {
		return UUID_PATTERN.matcher(value).matches();
	}

	private boolean isValidString(Object value) {
		return nonNull(value) && value instanceof String;
	}

}
