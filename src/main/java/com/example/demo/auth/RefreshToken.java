package com.example.demo.auth;

import java.time.Instant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Uzun ömürlü yenileme belirteci. Belirtecin kendisi saklanmaz, yalnızca SHA-256 özeti tutulur.
 * Her kullanımda yenisiyle değiştirilir (rotation). Aynı "aile"den eski bir belirteç tekrar kullanılırsa
 * çalınmış sayılır ve ailenin tamamı iptal edilir.
 */
@Entity
@Table(name = "refresh_tokens", indexes = { @Index(columnList = "userId"), @Index(columnList = "family") })
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, unique = true, length = 64)
	private String tokenHash;

	/** Aynı girişten doğan belirteç zinciri. */
	@Column(nullable = false, length = 36)
	private String family;

	@Column(nullable = false)
	private Instant expiresAt;

	private Instant revokedAt;

	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	public boolean isActive(Instant now) {
		return revokedAt == null && expiresAt.isAfter(now);
	}
}
