package es.tatai.security.provider;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PermissionsResponse {

	@JsonProperty("sub")
	private String subject;

	@JsonProperty("iss")
	private String issuer;

	@JsonProperty("aud")
	private String audience;

	@JsonProperty("typ")
	private String type;

	@JsonProperty("authorization")
	private AuthorizationResponse authorization;

}
