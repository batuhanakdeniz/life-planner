package com.example.demo.auth;

import java.time.Duration;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.auth.AuthDtos.*;
import com.example.demo.common.tenant.TenantContext;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Kayıt, giriş, belirteç yenileme ve çıkış.
 * <ul>
 * <li>Erişim belirteci (JWT, 15 dk): her istekte {@code Authorization: Bearer …} başlığıyla gönderilir.</li>
 * <li>Yenileme belirteci (30 gün): web'de HttpOnly + SameSite=Strict çerezde, telefon uygulamasında yanıt gövdesinde.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	static final String COOKIE = "lp_refresh";
	static final String COOKIE_PATH = "/api/auth";

	private final AuthService auth;
	private final LoginRateLimiter limiter;
	private final AuthProperties props;

	public AuthController(AuthService auth, LoginRateLimiter limiter, AuthProperties props) {
		this.auth = auth;
		this.limiter = limiter;
		this.props = props;
	}

	@PostMapping("/register")
	public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest req, HttpServletRequest http) {
		var key = "register|" + http.getRemoteAddr();
		limiter.check(key, LoginRateLimiter.MAX_REGISTRATIONS);
		limiter.record(key);
		boolean web = "web".equals(req.client());
		return respond(auth.register(req, web), web, http, HttpStatus.CREATED);
	}

	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
		var ipKey = "login-ip|" + http.getRemoteAddr();
		var key = "login|" + http.getRemoteAddr() + "|" + AuthService.normalizeEmail(req.email());
		limiter.check(ipKey, LoginRateLimiter.MAX_LOGIN_FAILURES_PER_IP);
		limiter.check(key, LoginRateLimiter.MAX_LOGIN_FAILURES);
		boolean web = "web".equals(req.client());
		try {
			var issued = auth.login(req, web);
			limiter.reset(key);
			return respond(issued, web, http, HttpStatus.OK);
		}
		catch (RuntimeException e) {
			limiter.record(key);
			limiter.record(ipKey);
			throw e;
		}
	}

	@PostMapping("/refresh")
	public ResponseEntity<TokenResponse> refresh(@RequestBody(required = false) @Valid RefreshRequest req,
			@CookieValue(name = COOKIE, required = false) String cookie, HttpServletRequest http) {
		var fromBody = req != null ? req.refreshToken() : null;
		boolean web = fromBody == null;
		return respond(auth.refresh(web ? cookie : fromBody, web), web, http, HttpStatus.OK);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@RequestBody(required = false) RefreshRequest req,
			@CookieValue(name = COOKIE, required = false) String cookie, HttpServletRequest http) {
		auth.logout(req != null && req.refreshToken() != null ? req.refreshToken() : cookie);
		return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie(http, "", Duration.ZERO)).build();
	}

	@GetMapping("/me")
	public UserView me() {
		return auth.me(TenantContext.requireUser());
	}

	@PostMapping("/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePassword(@Valid @RequestBody ChangePasswordRequest req) {
		auth.changePassword(TenantContext.requireUser(), req);
	}

	// --- Otomasyon için API anahtarları (yalnızca bülten uçları) ---
	@GetMapping("/api-tokens")
	public List<ApiTokenView> apiTokens() {
		return auth.apiTokens(TenantContext.requireUser());
	}

	@PostMapping("/api-tokens")
	@ResponseStatus(HttpStatus.CREATED)
	public ApiTokenCreated createApiToken(@Valid @RequestBody ApiTokenRequest req) {
		return auth.createApiToken(TenantContext.requireUser(), req);
	}

	@DeleteMapping("/api-tokens/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteApiToken(@PathVariable long id) {
		auth.deleteApiToken(TenantContext.requireUser(), id);
	}

	private ResponseEntity<TokenResponse> respond(AuthService.Issued issued, boolean web, HttpServletRequest http, HttpStatus status) {
		var res = ResponseEntity.status(status).header(HttpHeaders.CACHE_CONTROL, "no-store");
		if (web) {
			res.header(HttpHeaders.SET_COOKIE, cookie(http, issued.refreshToken(), props.refreshTtl()));
		}
		return res.body(issued.body());
	}

	private String cookie(HttpServletRequest http, String value, Duration maxAge) {
		return ResponseCookie.from(COOKIE, value)
				.httpOnly(true)
				.secure(props.secureCookie() || http.isSecure())
				.sameSite("Strict")
				.path(COOKIE_PATH)
				.maxAge(maxAge)
				.build().toString();
	}
}
