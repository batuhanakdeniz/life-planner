package com.example.demo.auth;

import java.time.Instant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Uygulama kullanıcısı. Şifre yalnızca BCrypt özeti olarak saklanır. */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Küçük harfe çevrilmiş e-posta. */
	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(nullable = false, length = 100)
	private String passwordHash;

	@Column(length = 80)
	private String displayName;

	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();
}
