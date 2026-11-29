package com.example.demo.auth;

import java.time.Instant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Otomasyon için kişisel API anahtarı (ör. günlük bülten görevi). Yalnızca kendi kapsamındaki uç noktalara
 * erişebilir. Anahtarın kendisi bir kez gösterilir; veritabanında SHA-256 özeti tutulur.
 */
@Entity
@Table(name = "api_tokens", indexes = @Index(columnList = "userId"))
@Getter
@Setter
@NoArgsConstructor
public class ApiToken {

	public static final String SCOPE_BULLETIN = "bulletin";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 80)
	private String name;

	@Column(nullable = false, length = 32)
	private String scope;

	@Column(nullable = false, unique = true, length = 64)
	private String tokenHash;

	/** Anahtarın ilk birkaç karakteri; listede tanımak için. */
	@Column(nullable = false, length = 16)
	private String prefix;

	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	private Instant lastUsedAt;
}
