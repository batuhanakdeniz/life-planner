package com.example.demo.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/** Rastgele belirteç üretimi ve özetleme. */
final class Tokens {

	static final String REFRESH_PREFIX = "lprt_";
	static final String API_PREFIX = "lpat_";

	private static final SecureRandom RANDOM = new SecureRandom();

	private Tokens() {
	}

	/** 256 bit rastgele, URL'de güvenli belirteç. */
	static String random(String prefix) {
		var bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		return prefix + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	static String sha256(String token) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
		}
		catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
