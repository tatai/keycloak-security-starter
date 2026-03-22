# Keycloak Security Starter

Spring Boot auto-configuration starter for securing REST APIs with Keycloak opaque token introspection. Include it as a dependency and get a fully configured `SecurityFilterChain` with CORS, stateless sessions, and OAuth2 resource server out of the box.

## Features

- **Opaque token introspection** via Keycloak — tokens are validated on every request against Keycloak's authorization endpoint.
- **CORS configurable via properties** — sensible defaults with no code required; override per environment in `application.yml`.
- **Pluggable URL authorization** — permit-all by default, replace with your own rules by registering a single bean.
- **`SecurityToken` utility** — inject it anywhere to read the current user's ID, subject, or scopes without touching the `SecurityContext` directly.
- **`@ConditionalOnMissingBean` everywhere** — every default can be replaced by registering your own bean; no need to exclude auto-configurations.

## Installation

```xml
<dependency>
    <groupId>es.tatai.security</groupId>
    <artifactId>keycloak-security-starter</artifactId>
</dependency>
```

## Quick start

The only mandatory step is providing an `AuthorizationService` bean. The starter ships `KeycloakAuthorizationService` for this purpose:

```java
@Configuration
public class SecurityConfig {

    @Bean
    public AuthorizationService authorizationService(/* your Keycloak client deps */) {
        return new KeycloakAuthorizationService(...);
    }
}
```

Everything else — filter chain, CORS, URL rules — is auto-configured with defaults.

## Configuration properties

CORS defaults can be overridden in `application.properties` / `application.yml` without writing any Java code:

| Property | Default | Description |
|---|---|---|
| `security.cors.allowed-origins` | `*` | List of allowed origins |
| `security.cors.allowed-methods` | `GET, POST, PUT, DELETE, OPTIONS` | List of allowed HTTP methods |
| `security.cors.allowed-headers` | `Accept, Content-Length, Content-Type, Authorization` | List of allowed request headers |
| `security.cors.max-age` | `3600` | Pre-flight cache duration in seconds |

Example:

```yaml
security:
  cors:
    allowed-origins:
      - https://app.example.com
    allowed-methods:
      - GET
      - POST
    max-age: 7200
```

## Customization

### URL authorization rules

Register a `UrlSecurityConfigurer` bean to replace the default permit-all policy:

```java
@Bean
public UrlSecurityConfigurer urlSecurityConfigurer() {
    return urlRegistry -> urlRegistry
        .requestMatchers("/public/**").permitAll()
        .requestMatchers("/admin/**").hasAuthority("SCOPE_admin")
        .anyRequest().authenticated();
}
```

### CORS (advanced)

For complex CORS scenarios that go beyond what properties support, register a `CorsConfigurationSourceConfigurer` bean. This completely replaces the property-based default:

```java
@Bean
public CorsConfigurationSourceConfigurer corsConfigurer() {
    return () -> {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("https://app.example.com"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        config.setAllowedHeaders(List.of("Accept", "Content-Type", "Authorization"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    };
}
```

## `SecurityToken` utility

`SecurityToken` is a request-scoped bean that exposes the current authenticated principal's claims:

```java
@RestController
@RequiredArgsConstructor
public class MeController {

    private final SecurityToken securityToken;

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        UUID userId = securityToken.getUserId().orElseThrow();
        boolean canWrite = securityToken.hasScope("write:data");
        return ResponseEntity.ok(Map.of("id", userId, "canWrite", canWrite));
    }
}
```

| Method | Returns | Description |
|---|---|---|
| `getUserId()` | `Optional<UUID>` | Subject claim parsed as `UUID` |
| `getSubject()` | `Optional<String>` | Raw subject claim |
| `hasScope(String)` | `boolean` | Checks for `SCOPE_<scope>` in granted authorities |

## Architecture

```
HTTP Request (Bearer token)
  → SecurityFilterChain  (stateless, CSRF disabled, OAuth2 resource server)
  → KeycloakOpaqueTokenIntrospector.introspect(token)
  → KeycloakAuthorizationService  →  Keycloak REST API
  → OAuth2IntrospectionAuthenticatedPrincipal (scopes → GrantedAuthorities)
  → SecurityContext
```
