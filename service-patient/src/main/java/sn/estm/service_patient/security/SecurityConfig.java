package sn.estm.service_patient.security;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	    @Bean
	    public SecurityFilterChain filterChain(HttpSecurity http,
	                                           JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
	        http
	            .csrf(csrf -> csrf.disable())
	            .authorizeHttpRequests(auth -> auth
	                .requestMatchers("/actuator/health/**").permitAll()
	                .anyRequest().authenticated())
	            .oauth2ResourceServer(oauth2 -> oauth2
	                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));
	        return http.build();
	    }

	    @Bean
	    public JwtAuthenticationConverter jwtAuthenticationConverter() {
	        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
	        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
	            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
	            if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
	                return List.<GrantedAuthority>of();
	            }
	            return roles.stream()
	                    .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
	                    .toList();
	        });
	        return converter;
	    }
	    @Bean
	    public CorsConfigurationSource corsConfigurationSource() {
	        CorsConfiguration config = new CorsConfiguration();
	        config.setAllowedOrigins(List.of("http://localhost:4200"));
	        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
	        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
	        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
	        source.registerCorsConfiguration("/**", config);
	        return source;
	    }
}
