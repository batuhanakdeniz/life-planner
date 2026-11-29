package com.example.demo.auth;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.auth.AuthDtos.*;
import com.example.demo.common.NotFoundException;

@Service
@Transactional
public class AuthService {

	/** Giriş başarısızsa her durumda aynı mesaj: hangi e-postaların kayıtlı olduğu sızmasın. */
	static final String BAD_CREDENTIALS = "E-posta ya da şifre hatalı";
	static final String BAD_REFRESH = "Oturumun süresi doldu, tekrar giriş yap";

	/** Var olmayan kullanıcıda da şifre karşılaştırması yapılır ki yanıt süresi farkı e-postayı ele vermesin. */
	private final String dummyHash;

	private final UserRepository users;
	private final RefreshTokenRepository refreshTokens;
	private final ApiTokenRepository apiTokens;
	private final PasswordEncoder passwords;
	private final JwtEncoder jwt;
	private final AuthProperties props;
	private final NewUserSetup newUserSetup;
	private final Clock clock;

	/** Yeni bir girişin ya da yenilemenin sonucu; refreshToken çereze ya da gövdeye konur. */
	public record Issued(TokenResponse body, String refreshToken) {
	}

	public AuthService(UserRepository users, RefreshTokenRepository refreshTokens, ApiTokenRepository apiTokens,
			PasswordEncoder passwords, JwtEncoder jwt, AuthProperties props, NewUserSetup newUserSetup) {
		this.users = users;
		this.refreshTokens = refreshTokens;
		this.apiTokens = apiTokens;
		this.passwords = passwords;
		this.jwt = jwt;
		this.props = props;
		this.newUserSetup = newUserSetup;
		this.clock = Clock.systemUTC();
		this.dummyHash = passwords.encode("zamanlama-icin-sahte-sifre");
	}

	static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	/** BCrypt en fazla 72 baytı dikkate alır; daha uzun şifreler sessizce kırpılmasın diye reddedilir. */
	static void checkPasswordLength(String password) {
		if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new IllegalArgumentException("Şifre çok uzun (en fazla 72 bayt)");
		}
		if (password.isBlank() || password.length() < 8) {
			throw new IllegalArgumentException("Şifre en az 8 karakter olmalı");
		}
	}

	// ---------- Kayıt ve giriş ----------
	/**
	 * İşlem dışında çalışır: hazır veriler yeni kullanıcının adına, kendi işleminde eklenir
	 * (kullanıcı kimliği oturum açılırken belirlendiği için mevcut işleme katılamaz).
	 */
	@Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
	public Issued register(RegisterRequest req, boolean webClient) {
		if (!props.registrationOpen()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Yeni hesap açma şu an kapalı");
		}
		checkPasswordLength(req.password());
		var email = normalizeEmail(req.email());
		if (users.existsByEmail(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu e-postayla açılmış bir hesap var");
		}
		var u = new User();
		u.setEmail(email);
		u.setPasswordHash(passwords.encode(req.password()));
		u.setDisplayName(req.displayName() != null && !req.displayName().isBlank() ? req.displayName().trim() : null);
		users.saveAndFlush(u);
		newUserSetup.setUp(u.getId());
		return issue(u, UUID.randomUUID().toString(), webClient);
	}

	public Issued login(LoginRequest req, boolean webClient) {
		var user = users.findByEmail(normalizeEmail(req.email()));
		var hash = user.map(User::getPasswordHash).orElse(dummyHash);
		boolean ok = passwords.matches(req.password(), hash);
		if (user.isEmpty() || !ok) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_CREDENTIALS);
		}
		return issue(user.get(), UUID.randomUUID().toString(), webClient);
	}

	/**
	 * Yenileme belirtecini yenisiyle değiştirir. İptal edilmiş bir belirteç tekrar gelirse belirteç çalınmış
	 * olabilir: o girişe ait tüm belirteçler iptal edilir.
	 */
	@Transactional(noRollbackFor = ResponseStatusException.class)
	public Issued refresh(String refreshToken, boolean webClient) {
		if (refreshToken == null || !refreshToken.startsWith(Tokens.REFRESH_PREFIX)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_REFRESH);
		}
		var now = clock.instant();
		var token = refreshTokens.findByTokenHash(Tokens.sha256(refreshToken))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_REFRESH));
		if (token.getRevokedAt() != null) {
			refreshTokens.revokeFamily(token.getFamily(), now);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_REFRESH);
		}
		if (!token.isActive(now)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_REFRESH);
		}
		token.setRevokedAt(now);
		var user = users.findById(token.getUserId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_REFRESH));
		return issue(user, token.getFamily(), webClient);
	}

	/** Çıkış: bu girişe ait yenileme belirteçleri iptal edilir. Erişim belirteci kısa ömürlüdür, kendiliğinden düşer. */
	public void logout(String refreshToken) {
		if (refreshToken == null) {
			return;
		}
		refreshTokens.findByTokenHash(Tokens.sha256(refreshToken))
				.ifPresent(t -> refreshTokens.revokeFamily(t.getFamily(), clock.instant()));
	}

	/** Şifre değişince tüm cihazlardaki oturumlar kapanır. */
	public void changePassword(long userId, ChangePasswordRequest req) {
		var u = users.findById(userId).orElseThrow(() -> new NotFoundException("Kullanıcı", userId));
		if (!passwords.matches(req.currentPassword(), u.getPasswordHash())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mevcut şifre hatalı");
		}
		checkPasswordLength(req.newPassword());
		u.setPasswordHash(passwords.encode(req.newPassword()));
		refreshTokens.revokeAllForUser(userId, clock.instant());
	}

	@Transactional(readOnly = true)
	public UserView me(long userId) {
		return users.findById(userId).map(UserView::from).orElseThrow(() -> new NotFoundException("Kullanıcı", userId));
	}

	private Issued issue(User u, String family, boolean webClient) {
		var now = clock.instant();
		var claims = JwtClaimsSet.builder()
				.issuer(JwtConfig.ISSUER)
				.subject(u.getId().toString())
				.issuedAt(now)
				.expiresAt(now.plus(props.accessTtl()))
				.id(UUID.randomUUID().toString())
				.claim("typ", "access")
				.build();
		var access = jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

		var refresh = Tokens.random(Tokens.REFRESH_PREFIX);
		var rt = new RefreshToken();
		rt.setUserId(u.getId());
		rt.setTokenHash(Tokens.sha256(refresh));
		rt.setFamily(family);
		rt.setExpiresAt(now.plus(props.refreshTtl()));
		refreshTokens.save(rt);

		var body = new TokenResponse(access, "Bearer", props.accessTtl().toSeconds(), webClient ? null : refresh, UserView.from(u));
		return new Issued(body, refresh);
	}

	// ---------- API anahtarları ----------
	@Transactional(readOnly = true)
	public List<ApiTokenView> apiTokens(long userId) {
		return apiTokens.findByUserIdOrderByCreatedAtDesc(userId).stream().map(ApiTokenView::from).toList();
	}

	public ApiTokenCreated createApiToken(long userId, ApiTokenRequest req) {
		var token = Tokens.random(Tokens.API_PREFIX);
		var t = new ApiToken();
		t.setUserId(userId);
		t.setName(req.name().trim());
		t.setScope(ApiToken.SCOPE_BULLETIN);
		t.setTokenHash(Tokens.sha256(token));
		t.setPrefix(token.substring(0, 12));
		apiTokens.save(t);
		return new ApiTokenCreated(ApiTokenView.from(t), token);
	}

	public void deleteApiToken(long userId, long id) {
		apiTokens.delete(apiTokens.findByIdAndUserId(id, userId).orElseThrow(() -> new NotFoundException("API anahtarı", id)));
	}

	/** API anahtarını doğrular; geçerliyse sahibinin kimliğini döner. */
	public java.util.Optional<ApiToken> authenticateApiToken(String token) {
		if (token == null || !token.startsWith(Tokens.API_PREFIX)) {
			return java.util.Optional.empty();
		}
		var found = apiTokens.findByTokenHash(Tokens.sha256(token));
		found.ifPresent(t -> t.setLastUsedAt(clock.instant()));
		return found;
	}

	/** Süresi geçmiş yenileme belirteçlerini temizler. */
	@Scheduled(cron = "0 30 4 * * *", zone = "Europe/Istanbul")
	public void purgeExpired() {
		refreshTokens.deleteExpired(clock.instant().minus(java.time.Duration.ofDays(1)));
	}
}
