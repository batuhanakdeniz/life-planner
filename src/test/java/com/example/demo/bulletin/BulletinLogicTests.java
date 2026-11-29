package com.example.demo.bulletin;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class BulletinLogicTests {

	private static final LocalDate OCT14 = LocalDate.of(2026, 10, 14);

	private static ZonedDateTime tr(String dateTime) {
		return ZonedDateTime.of(java.time.LocalDateTime.parse(dateTime), BulletinService.TR);
	}

	// ---------- Zaman penceresi ----------
	@Test
	void defaultWindowIsPreviousNoonToNoonInTurkey() {
		var c = new BulletinChannel();
		c.setHandle("@kanal");
		var w = BulletinService.window(c, OCT14);
		assertThat(w.windowEnd()).isEqualTo(tr("2026-10-14T12:00").toInstant());
		assertThat(w.windowStart()).isEqualTo(tr("2026-10-13T12:00").toInstant());
		assertThat(w.url()).isEqualTo("https://www.youtube.com/@kanal/videos");
	}

	@Test
	void cutoffAfterRunTimeUsesPreviousDaysCutoff() {
		var c = new BulletinChannel();
		c.setHandle("@kanal");
		c.setCutoffTime(LocalTime.of(18, 0)); // 12:05'te henüz gelmemiş
		c.setLookbackHours(48);
		var w = BulletinService.window(c, OCT14);
		assertThat(w.windowEnd()).isEqualTo(tr("2026-10-13T18:00").toInstant());
		assertThat(w.windowStart()).isEqualTo(tr("2026-10-11T18:00").toInstant());
	}

	// ---------- Bekleyen günler (telafi) ----------
	@Test
	void beforeRunTimeTodayIsNotDueYet() {
		var last = Optional.of(OCT14.minusDays(1));
		assertThat(BulletinService.pendingDates(tr("2026-10-14T11:00"), last)).isEmpty();
		assertThat(BulletinService.pendingDates(tr("2026-10-14T12:10"), last)).containsExactly(OCT14);
	}

	@Test
	void missedDaysAreCaughtUpButCappedAtSeven() {
		assertThat(BulletinService.pendingDates(tr("2026-10-14T13:00"), Optional.of(LocalDate.of(2026, 10, 11))))
				.containsExactly(LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 13), OCT14);
		var many = BulletinService.pendingDates(tr("2026-10-14T13:00"), Optional.of(LocalDate.of(2026, 9, 1)));
		assertThat(many).hasSize(7).first().isEqualTo(LocalDate.of(2026, 10, 8));
	}

	@Test
	void firstEverRunOnlyMakesLatestDay() {
		assertThat(BulletinService.pendingDates(tr("2026-10-14T09:00"), Optional.empty())).containsExactly(OCT14.minusDays(1));
	}



	@Test
	void handleNormalization() {
		assertThat(BulletinService.normalizeHandle(" TEDx ")).isEqualTo("@TEDx");
		assertThat(BulletinService.normalizeHandle("https://www.youtube.com/@TEDx/videos/")).isEqualTo("https://www.youtube.com/@TEDx");
		assertThat(BulletinService.videosUrl("https://www.youtube.com/channel/UC123")).isEqualTo("https://www.youtube.com/channel/UC123/videos");
	}
}
