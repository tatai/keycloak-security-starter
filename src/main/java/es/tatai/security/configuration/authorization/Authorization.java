package es.tatai.security.configuration.authorization;

import lombok.Data;

import java.util.List;

@Data
public class Authorization {

	private final List<String> scopes;

}
