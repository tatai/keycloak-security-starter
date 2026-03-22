package es.tatai.security.configuration.authorization;

import lombok.Data;

@Data
public class Permissions {

	private final String subject;
	private final String issuer;
	private final String audience;
	private final String type;
	private final Authorization authorization;

}
