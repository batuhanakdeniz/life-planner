package com.example.demo.auth;

import java.time.Instant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

	private AuthDtos() {
	}

	/**
	 * @param client "web" ise yenileme belirteci yalnızca HttpOnly çerezle verilir (JavaScript göremez);
	 *               diğer istemciler (telefon uygulaması) belirteci yanıt gövdesinde alır ve güvenli depoda saklar.
	 */
	public record RegisterRequest(
			@NotBlank @Email @Size(max = 254) String email,
			@NotBlank @Size(min = 8, max = 72) String password,
			@Size(max = 80) String displayName,
			@Pattern(regexp = "web|mobile") String client) {
	}

	public record LoginRequest(
			@NotBlank @Size(max = 254) String email,
			@NotBlank @Size(max = 72) String password,
			@Pattern(regexp = "web|mobile") String client) {
	}

	/** Web'de gövde boş bırakılır, belirteç çerezden okunur. */
	public record RefreshRequest(@Size(max = 200) String refreshToken, @Pattern(regexp = "web|mobile") String client) {
	}

	public record ChangePasswordRequest(@NotBlank @Size(max = 72) String currentPassword,
			@NotBlank @Size(min = 8, max = 72) String newPassword) {
	}

	public record UserView(Long id, String email, String displayName, Instant createdAt) {

		static UserView from(User u) {
			return new UserView(u.getId(), u.getEmail(), u.getDisplayName(), u.getCreatedAt());
		}
	}

	/** refreshToken web istemcisinde null'dır (çerezde). */
	public record TokenResponse(String accessToken, String tokenType, long expiresIn, String refreshToken, UserView user) {
	}

	public record ApiTokenRequest(@NotBlank @Size(max = 80) String name) {
	}

	public record ApiTokenView(Long id, String name, String scope, String prefix, Instant createdAt, Instant lastUsedAt) {

		static ApiTokenView from(ApiToken t) {
			return new ApiTokenView(t.getId(), t.getName(), t.getScope(), t.getPrefix(), t.getCreatedAt(), t.getLastUsedAt());
		}
	}

	/** Anahtar yalnızca oluşturulduğunda bir kez döner. */
	public record ApiTokenCreated(ApiTokenView info, String token) {
	}
}
