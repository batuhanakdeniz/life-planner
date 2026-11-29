package com.example.demo.common.tenant;

import java.util.function.Supplier;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Geçerli kullanıcının (veri sahibinin) kimliği. Normalde giriş yapmış kullanıcıdan gelir. Giriş olmayan
 * yerlerde (kayıt sırasında hazır verilerin eklenmesi, zamanlanmış görevler) açıkça belirtilir.
 * Kullanıcı yoksa {@link #NONE} döner ve sorgular hiçbir kayıt bulmaz.
 */
public final class TenantContext {

	/** Tüm kullanıcıların verisi (yalnızca zamanlanmış sistem görevleri için). */
	public static final Long SYSTEM = 0L;
	/** Kullanıcı yok: hiçbir kayıtla eşleşmez. */
	public static final Long NONE = -1L;
	/** Girişten önceki (tek kullanıcılı dönemden kalan) kayıtlar: hiçbir kullanıcıya görünmez. */
	public static final Long LEGACY = -2L;

	private static final ThreadLocal<Long> OVERRIDE = new ThreadLocal<>();

	private TenantContext() {
	}

	public static Long current() {
		var override = OVERRIDE.get();
		if (override != null) {
			return override;
		}
		var auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
			return NONE;
		}
		try {
			return Long.valueOf(auth.getName());
		}
		catch (NumberFormatException e) {
			return NONE;
		}
	}

	/** Giriş yapmış kullanıcının kimliği; yoksa hata. */
	public static long requireUser() {
		var id = current();
		if (id == null || id <= 0) {
			throw new IllegalStateException("Oturum açmış kullanıcı yok");
		}
		return id;
	}

	public static <T> T callAs(Long userId, Supplier<T> work) {
		var previous = OVERRIDE.get();
		OVERRIDE.set(userId);
		try {
			return work.get();
		}
		finally {
			if (previous == null) {
				OVERRIDE.remove();
			}
			else {
				OVERRIDE.set(previous);
			}
		}
	}

	public static void runAs(Long userId, Runnable work) {
		callAs(userId, () -> {
			work.run();
			return null;
		});
	}

	/** Tüm kullanıcıların verisi üzerinde çalışır (fiyat güncelleme gibi sistem görevleri). */
	public static void runAsSystem(Runnable work) {
		runAs(SYSTEM, work);
	}
}
