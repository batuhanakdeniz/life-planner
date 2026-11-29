package com.example.demo.auth;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;

/**
 * API güvenliği: oturumsuz (stateless), her istek JWT ile doğrulanır. Yalnızca kayıt/giriş/yenileme/çıkış
 * açıktır. API anahtarları yalnızca bülten görevinin uç noktalarına erişebilir.
 */
@Configuration
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

	static final String USER = "ROLE_USER";
	static final String BULLETIN = "SCOPE_" + ApiToken.SCOPE_BULLETIN;

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder(); // varsayılan: BCrypt
	}

	@Bean
	SecurityFilterChain api(HttpSecurity http, AuthService auth) throws Exception {
		var jwtConverter = new JwtAuthenticationConverter();
		jwtConverter.setJwtGrantedAuthoritiesConverter(jwt -> List.of(new SimpleGrantedAuthority(USER)));

		var bearer = new DefaultBearerTokenResolver();
		// API anahtarları JWT değildir; onları ApiTokenFilter işler
		org.springframework.security.oauth2.server.resource.web.BearerTokenResolver resolver = req -> {
			var token = bearer.resolve(req);
			return token != null && token.startsWith(Tokens.API_PREFIX) ? null : token;
		};

		http
				// Kimlik başlıkla taşındığı için CSRF koruması gerekmez; yenileme çerezi SameSite=Strict ve yalnızca /api/auth'a gider
				.csrf(c -> c.disable())
				.cors(c -> { })
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.httpBasic(b -> b.disable())
				.formLogin(f -> f.disable())
				.logout(l -> l.disable())
				.requestCache(r -> r.disable())
				.authorizeHttpRequests(a -> a
						.requestMatchers("/error").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/bulletins/pending", "/api/bulletins/plan").hasAnyAuthority(USER, BULLETIN)
						.requestMatchers(HttpMethod.PUT, "/api/bulletins/*").hasAnyAuthority(USER, BULLETIN)
						.requestMatchers("/api/**").hasAuthority(USER)
						.anyRequest().denyAll())
				.oauth2ResourceServer(o -> o
						.bearerTokenResolver(resolver)
						.jwt(j -> j.jwtAuthenticationConverter(jwtConverter))
						.authenticationEntryPoint((req, res, ex) -> problem(res, HttpStatus.UNAUTHORIZED, "Giriş yapman gerekiyor")))
				.exceptionHandling(e -> e
						.authenticationEntryPoint((req, res, ex) -> problem(res, HttpStatus.UNAUTHORIZED, "Giriş yapman gerekiyor"))
						.accessDeniedHandler((req, res, ex) -> problem(res, HttpStatus.FORBIDDEN, "Bu işlem için yetkin yok")))
				.addFilterBefore(new ApiTokenFilter(auth), BearerTokenAuthenticationFilter.class)
				.headers(h -> h
						.contentSecurityPolicy(c -> c.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
						.referrerPolicy(r -> r.policy(ReferrerPolicy.NO_REFERRER)));
		return http.build();
	}

	private static void problem(HttpServletResponse res, HttpStatus status, String detail) throws java.io.IOException {
		res.setStatus(status.value());
		res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
		res.setCharacterEncoding("UTF-8");
		res.getWriter().write("{\"status\":" + status.value() + ",\"title\":\"" + status.getReasonPhrase() + "\",\"detail\":\"" + detail + "\"}");
	}

	/**
	 * Web arayüzü Vite proxy'si üzerinden aynı adresten eriştiği için CORS gerekmez; telefon uygulaması da
	 * tarayıcı olmadığından CORS'a takılmaz. Başka bir adresten tarayıcı erişimi gerekirse
	 * {@code lifeplanner.cors.allowed-origin-patterns} ile izin verilir.
	 */
	@Bean
	CorsConfigurationSource corsConfigurationSource(@Value("${lifeplanner.cors.allowed-origin-patterns:http://localhost:[*],http://127.0.0.1:[*]}") List<String> origins) {
		var cfg = new CorsConfiguration();
		cfg.setAllowedOriginPatterns(origins);
		cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
		cfg.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		var source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/**", cfg);
		return source;
	}
}
