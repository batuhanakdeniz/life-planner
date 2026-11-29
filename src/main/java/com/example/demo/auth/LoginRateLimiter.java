package com.example.demo.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Kaba kuvvet denemelerine karşı basit, bellek içi sınırlayıcı. Aynı anahtar (IP + e-posta ya da IP) için
 * belirli sürede izin verilen başarısız deneme sayısı aşılırsa istek 429 ile reddedilir.
 */
@Component
class LoginRateLimiter {

	static final int MAX_LOGIN_FAILURES = 5;
	/** Aynı IP'den farklı e-postalar denenerek yapılan taramalara karşı. */
	static final int MAX_LOGIN_FAILURES_PER_IP = 50;
	static final int MAX_REGISTRATIONS = 10;
	static final Duration WINDOW = Duration.ofMinutes(15);

	private final ConcurrentHashMap<String, Deque<Instant>> attempts = new ConcurrentHashMap<>();
	private final Clock clock;

	LoginRateLimiter() {
		this(Clock.systemUTC());
	}

	LoginRateLimiter(Clock clock) {
		this.clock = clock;
	}

	void check(String key, int max) {
		var q = attempts.get(key);
		if (q == null) {
			return;
		}
		synchronized (q) {
			prune(q);
			if (q.size() >= max) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Çok fazla deneme. Biraz sonra tekrar dene.");
			}
		}
	}

	void record(String key) {
		var q = attempts.computeIfAbsent(key, k -> new ArrayDeque<>());
		synchronized (q) {
			prune(q);
			q.addLast(clock.instant());
		}
		if (attempts.size() > 10_000) {
			attempts.entrySet().removeIf(e -> {
				synchronized (e.getValue()) {
					prune(e.getValue());
					return e.getValue().isEmpty();
				}
			});
		}
	}

	void reset(String key) {
		attempts.remove(key);
	}

	private void prune(Deque<Instant> q) {
		var cutoff = clock.instant().minus(WINDOW);
		while (!q.isEmpty() && q.peekFirst().isBefore(cutoff)) {
			q.pollFirst();
		}
	}
}
