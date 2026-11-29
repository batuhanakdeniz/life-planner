package com.example.demo.auth;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Kimlik doğrulama ayarları ({@code lifeplanner.auth.*}).
 *
 * @param jwtSecret         Base64 ile kodlanmış en az 32 baytlık anahtar. Boşsa {@code secretFile} kullanılır.
 * @param secretFile        Anahtar dosyası; yoksa ilk açılışta rastgele üretilir (yalnızca sahibi okuyabilir).
 * @param accessTtl         Erişim belirtecinin (JWT) ömrü.
 * @param refreshTtl        Yenileme belirtecinin ömrü.
 * @param registrationOpen  Yeni hesap açılabilir mi.
 * @param secureCookie      Yenileme çerezi her zaman Secure olsun mu (HTTPS arkasında yayında true yapılmalı).
 */
@ConfigurationProperties("lifeplanner.auth")
public record AuthProperties(String jwtSecret, String secretFile, Duration accessTtl, Duration refreshTtl,
		boolean registrationOpen, boolean secureCookie) {

	public AuthProperties {
		accessTtl = accessTtl != null ? accessTtl : Duration.ofMinutes(15);
		refreshTtl = refreshTtl != null ? refreshTtl : Duration.ofDays(30);
	}
}
