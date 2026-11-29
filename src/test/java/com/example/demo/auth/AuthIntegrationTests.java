package com.example.demo.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTests {

	private static final JsonMapper JSON = JsonMapper.builder().build();

	@Autowired
	MockMvc mvc;

	record Session(String access, String refresh) {
	}

	private JsonNode call(MockHttpServletRequestBuilder req, int status) throws Exception {
		var body = mvc.perform(req).andExpect(status().is(status)).andReturn().getResponse().getContentAsString();
		return body.isEmpty() ? null : JSON.readTree(body);
	}

	private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder req, String body) {
		return req.contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private static MockHttpServletRequestBuilder as(Session s, MockHttpServletRequestBuilder req) {
		return req.header("Authorization", "Bearer " + s.access());
	}

	private Session register(String email) throws Exception {
		var res = call(json(post("/api/auth/register"), """
				{"email":"%s","password":"dogru-at-pil-zimba","client":"mobile"}""".formatted(email)), 201);
		return new Session(res.get("accessToken").asString(), res.get("refreshToken").asString());
	}

	private static String email() {
		return "k" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
	}

	@Test
	void apiRequiresLogin() throws Exception {
		call(get("/api/tasks"), 401);
		mvc.perform(get("/api/tasks").header("Authorization", "Bearer bozuk.belirtec.x")).andExpect(status().isUnauthorized());
	}

	@Test
	void usersCannotSeeOrChangeEachOthersData() throws Exception {
		var a = register(email());
		var b = register(email());

		var task = call(json(as(a, post("/api/tasks")), "{\"title\":\"A'nın görevi\",\"dueDate\":\"2026-11-29\"}"), 201);
		long id = task.get("id").asLong();

		assertThat(call(as(b, get("/api/tasks?date=2026-11-29")), 200)).isEmpty();
		call(json(as(b, put("/api/tasks/" + id)), "{\"title\":\"ele geçirildi\"}"), 404);
		call(as(b, delete("/api/tasks/" + id)), 404);
		call(as(b, post("/api/tasks/" + id + "/complete")), 404);

		var mine = call(as(a, get("/api/tasks?date=2026-11-29")), 200);
		assertThat(mine).hasSize(1);
		assertThat(mine.get(0).get("title").asString()).isEqualTo("A'nın görevi");
		assertThat(mine.get(0).get("completed").asBoolean()).isFalse();

		// Benzersizlik kullanıcı bazında: iki kullanıcı aynı güne günlük yazabilir
		call(json(as(a, put("/api/journal/2026-11-29")), "{\"content\":\"A\"}"), 200);
		call(json(as(b, put("/api/journal/2026-11-29")), "{\"content\":\"B\"}"), 200);
		assertThat(call(as(b, get("/api/journal/2026-11-29")), 200).get("content").asString()).isEqualTo("B");

		// Hazır harcama sınıfları her yeni kullanıcıya ayrı eklenir
		assertThat(call(as(a, get("/api/finance/spending-categories")), 200)).isNotEmpty();
		assertThat(call(as(b, get("/api/finance/spending-categories")), 200)).isNotEmpty();
	}

	@Test
	void loginFailsWithGenericMessageAndIsRateLimited() throws Exception {
		var e = email();
		register(e);
		var unknown = call(json(post("/api/auth/login"), "{\"email\":\"yok@example.com\",\"password\":\"herhangi-bir\"}"), 401);
		var wrong = call(json(post("/api/auth/login"), "{\"email\":\"%s\",\"password\":\"yanlis-sifre\"}".formatted(e)), 401);
		assertThat(unknown.get("detail")).isEqualTo(wrong.get("detail"));

		for (int i = 0; i < 4; i++) {
			call(json(post("/api/auth/login"), "{\"email\":\"%s\",\"password\":\"yanlis-sifre\"}".formatted(e)), 401);
		}
		call(json(post("/api/auth/login"), "{\"email\":\"%s\",\"password\":\"dogru-at-pil-zimba\"}".formatted(e)), 429);
	}

	@Test
	void refreshTokenRotatesAndReuseRevokesTheSession() throws Exception {
		var s = register(email());
		var next = call(json(post("/api/auth/refresh"), "{\"refreshToken\":\"%s\"}".formatted(s.refresh())), 200);
		var newRefresh = next.get("refreshToken").asString();
		assertThat(newRefresh).isNotEqualTo(s.refresh());

		// Eski belirteç ikinci kez kullanıldı: çalınmış sayılır, zincirin tamamı iptal
		call(json(post("/api/auth/refresh"), "{\"refreshToken\":\"%s\"}".formatted(s.refresh())), 401);
		call(json(post("/api/auth/refresh"), "{\"refreshToken\":\"%s\"}".formatted(newRefresh)), 401);
	}

	@Test
	void logoutRevokesRefreshToken() throws Exception {
		var s = register(email());
		call(json(post("/api/auth/logout"), "{\"refreshToken\":\"%s\"}".formatted(s.refresh())), 204);
		call(json(post("/api/auth/refresh"), "{\"refreshToken\":\"%s\"}".formatted(s.refresh())), 401);
	}

	@Test
	void webClientGetsRefreshTokenOnlyAsHttpOnlyCookie() throws Exception {
		var res = mvc.perform(json(post("/api/auth/register"), """
				{"email":"%s","password":"dogru-at-pil-zimba","client":"web"}""".formatted(email())))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.refreshToken").doesNotExist())
				.andReturn().getResponse();
		var cookie = res.getHeader("Set-Cookie");
		assertThat(cookie).contains("lp_refresh=lprt_", "HttpOnly", "SameSite=Strict", "Path=/api/auth");

		var value = cookie.substring("lp_refresh=".length(), cookie.indexOf(';'));
		mvc.perform(post("/api/auth/refresh").cookie(new jakarta.servlet.http.Cookie("lp_refresh", value)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").exists())
				.andExpect(jsonPath("$.refreshToken").doesNotExist());
	}

	@Test
	void apiTokenOnlyReachesBulletinEndpoints() throws Exception {
		var s = register(email());
		var created = call(json(as(s, post("/api/auth/api-tokens")), "{\"name\":\"bülten görevi\"}"), 201);
		var token = created.get("token").asString();
		assertThat(token).startsWith("lpat_");

		mvc.perform(get("/api/bulletins/pending").header("Authorization", "Bearer " + token)).andExpect(status().isOk());
		mvc.perform(get("/api/tasks").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
		mvc.perform(get("/api/auth/api-tokens").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
		mvc.perform(get("/api/bulletins/pending").header("Authorization", "Bearer lpat_yanlis")).andExpect(status().isUnauthorized());

		call(as(s, delete("/api/auth/api-tokens/" + created.get("info").get("id").asLong())), 204);
		mvc.perform(get("/api/bulletins/pending").header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
	}

	@Test
	void tooLongPasswordIsRejected() throws Exception {
		call(json(post("/api/auth/register"), "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email(), "ş".repeat(40))), 400);
	}
}
