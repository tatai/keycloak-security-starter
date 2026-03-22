package es.tatai.security.configuration.cors;

import org.springframework.web.cors.CorsConfigurationSource;

public interface CorsConfigurationSourceConfigurer {

	CorsConfigurationSource configure();

}
