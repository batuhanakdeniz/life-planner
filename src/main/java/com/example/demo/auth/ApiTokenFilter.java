package com.example.demo.auth;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * {@code Authorization: Bearer lpat_…} biçimindeki API anahtarlarını doğrular. Anahtar yalnızca kendi kapsamının
 * yetkisini ({@code SCOPE_bulletin}) alır; diğer uç noktalar {@code ROLE_USER} istediği için erişilemez.
 */
class ApiTokenFilter extends OncePerRequestFilter {

	private final AuthService auth;

	ApiTokenFilter(AuthService auth) {
		this.auth = auth;
	}

	static String apiToken(HttpServletRequest req) {
		var header = req.getHeader("Authorization");
		if (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
			var token = header.substring(7).trim();
			if (token.startsWith(Tokens.API_PREFIX)) {
				return token;
			}
		}
		return null;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
		var token = apiToken(req);
		if (token != null) {
			var found = auth.authenticateApiToken(token);
			if (found.isEmpty()) {
				res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
				return;
			}
			var t = found.get();
			var authentication = new UsernamePasswordAuthenticationToken(t.getUserId().toString(), null,
					List.of(new SimpleGrantedAuthority("SCOPE_" + t.getScope())));
			var ctx = SecurityContextHolder.createEmptyContext();
			ctx.setAuthentication(authentication);
			SecurityContextHolder.setContext(ctx);
		}
		chain.doFilter(req, res);
	}
}
