package es.tatai.security.configuration.cors;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "security.cors")
@Data
public class CorsProperties {
	private List<String> allowedOrigins = List.of("*");
	private List<String> allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");
	private List<String> allowedHeaders = List.of("Accept", "Content-Length", "Content-Type", "Authorization");
	private long maxAge = 3600;
}
