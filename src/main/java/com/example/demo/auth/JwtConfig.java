package com.example.demo.auth;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/**
 * JWT imzalama anahtarı (HS256). Anahtar depoya asla girmez: ortam değişkeninden
 * ({@code LIFEPLANNER_JWT_SECRET}) ya da depo dışındaki bir dosyadan okunur.
 */
@Configuration
class JwtConfig {

	static final String ISSUER = "lifeplanner";
	private static final Logger log = LoggerFactory.getLogger(JwtConfig.class);

	@Bean
	SecretKey jwtKey(AuthProperties props) throws IOException {
		byte[] bytes;
		if (props.jwtSecret() != null && !props.jwtSecret().isBlank()) {
			bytes = Base64.getDecoder().decode(props.jwtSecret().trim());
		}
		else {
			bytes = loadOrCreate(Path.of(props.secretFile()));
		}
		if (bytes.length < 32) {
			throw new IllegalStateException("JWT anahtarı en az 32 bayt olmalı");
		}
		return new SecretKeySpec(bytes, "HmacSHA256");
	}

	private static byte[] loadOrCreate(Path file) throws IOException {
		if (Files.exists(file)) {
			return Base64.getDecoder().decode(Files.readString(file).trim());
		}
		var bytes = new byte[64];
		new SecureRandom().nextBytes(bytes);
		Files.createDirectories(file.toAbsolutePath().getParent());
		Files.writeString(file, Base64.getEncoder().encodeToString(bytes));
		try {
			Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
		}
		catch (UnsupportedOperationException e) {
			// POSIX olmayan dosya sistemi
		}
		log.info("Yeni JWT anahtarı oluşturuldu: {}", file);
		return bytes;
	}

	@Bean
	JwtEncoder jwtEncoder(SecretKey key) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(key));
	}

	@Bean
	JwtDecoder jwtDecoder(SecretKey key) {
		var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
		var notAccess = new OAuth2Error("invalid_token", "Erişim belirteci değil", null);
		decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(ISSUER),
				jwt -> "access".equals(jwt.getClaimAsString("typ")) ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(notAccess)));
		return decoder;
	}
}
