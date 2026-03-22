# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# Compile
mvn clean compile

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=KeycloakOpaqueTokenIntrospectorTest

# Run a single test method
mvn test -Dtest=KeycloakOpaqueTokenIntrospectorTest#methodName

# Build JAR (with sources)
mvn clean package

# Set up git hooks (required once after cloning)
./bootstrap.sh
```

## Architecture Overview

This is a **Spring Boot auto-configuration starter** — a shared library that other Spring Boot applications include as a dependency to get opaque token introspection via Keycloak.

**Auto-configuration entry point:** `AutoConfiguration.java` is registered in `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`, so Spring Boot discovers it automatically. All beans use `@ConditionalOnMissingBean` to allow consuming apps to override defaults.

**Request flow:**
```
HTTP Request (Bearer token)
  → SecurityFilterChain (stateless, CSRF disabled, OAuth2 resource server)
  → KeycloakOpaqueTokenIntrospector.introspect(token)
  → KeycloakAuthorizationService → Keycloak REST API
  → OAuth2IntrospectionAuthenticatedPrincipal (scopes become GrantedAuthorities)
  → SecurityContext
```

**Key extension points** (all use `@ConditionalOnMissingBean`):
- `AuthorizationService` — **must** be implemented by the consumer; drives token introspection
- `UrlSecurityConfigurer` — custom URL authorization rules (default: permit all)
- `CorsConfigurationSourceConfigurer` — custom CORS rules (default: allow all)

**`SecurityToken`** is a convenience bean exposing `getUserId()` (UUID), `getSubject()`, and `hasScope(String)` from the current security context. The `hasScope()` method auto-prefixes with `SCOPE_` when checking granted authorities.

## Package Structure

All production code is under `es.tatai.security`:
- `configuration/` — Spring Security wiring (`AutoConfiguration`, `RequestSecurityFilterChain`)
- `configuration/authorization/` — `Authorization` annotation, `AuthorizationService` interface, `Permissions` model
- `configuration/cors/` — CORS configurer interface and default implementation
- `configuration/url/` — URL security configurer interface and default implementation
- `provider/keycloak/` — Keycloak-specific implementations (`KeycloakAuthorizationService`, `KeycloakOpaqueTokenIntrospector`)
- `token/` — `SecurityToken` utility bean

Test classes mirror this structure under `src/test/` and use builder classes (e.g. `AuthorizationBuilder`, `PermissionsBuilder`) to construct test fixtures.
