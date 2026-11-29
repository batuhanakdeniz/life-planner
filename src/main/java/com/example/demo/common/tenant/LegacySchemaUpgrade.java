package com.example.demo.common.tenant;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.jpa.autoconfigure.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Tek kullanıcılı dönemden kalan PostgreSQL şemasını çok kullanıcılı yapıya hazırlar. Hibernate şemayı
 * güncellemeden önce çalışır; işi bitmişse hiçbir şey yapmaz.
 * <ol>
 * <li>Kullanıcıya ait tablolara {@code user_id} sütunu eklenir. Eski satırlar {@link TenantContext#LEGACY} ile
 * işaretlenir: silinmez ama hiçbir kullanıcıya görünmez (kullanıcı kararı: eski veri yeni hesaba taşınmadı).</li>
 * <li>Tek alanlı eski benzersizlik kısıtları (ör. günlükte "her tarih bir kez") kaldırılır; yerlerine Hibernate
 * kullanıcı bazında ({@code user_id} + alan) kısıt ekler.</li>
 * </ol>
 * Flyway'e geçildiğinde bu sınıf bir migration ile değiştirilmeli.
 */
@Configuration(proxyBeanMethods = false)
class LegacySchemaUpgrade {

	private static final Logger log = LoggerFactory.getLogger(LegacySchemaUpgrade.class);

	static final List<String> OWNED_TABLES = List.of("tasks", "habits", "habit_logs", "goals", "milestones", "journal_entries",
			"assets", "trades", "recurring_payments", "payment_logs", "statements", "statement_transactions", "category_rules",
			"spending_categories", "bulletins", "bulletin_channels", "bulletin_channel_digests", "bulletin_videos", "projects",
			"stored_files");

	/** tablo → kaldırılacak eski kısıtın tanımı */
	static final Map<String, String> LEGACY_UNIQUE = Map.of(
			"journal_entries", "UNIQUE (date)",
			"assets", "UNIQUE (symbol)",
			"bulletin_channels", "UNIQUE (handle)",
			"bulletins", "UNIQUE (date)",
			"projects", "UNIQUE (slug)",
			"spending_categories", "UNIQUE (name)",
			"category_rules", "UNIQUE (pattern, user_defined)");

	/** Hibernate (EntityManagerFactory) bu bean'den sonra başlasın. */
	@Bean
	static EntityManagerFactoryDependsOnPostProcessor entityManagerFactoryAfterLegacyUpgrade() {
		return new EntityManagerFactoryDependsOnPostProcessor("legacySchemaUpgrader");
	}

	@Bean
	Upgrader legacySchemaUpgrader(DataSource dataSource) throws SQLException {
		var upgrader = new Upgrader();
		try (var c = dataSource.getConnection()) {
			if ("PostgreSQL".equals(c.getMetaData().getDatabaseProductName())) {
				upgrade(c);
			}
		}
		return upgrader;
	}

	static final class Upgrader {
	}

	private static void upgrade(Connection c) throws SQLException {
		for (var table : OWNED_TABLES) {
			if (exists(c, "select 1 from information_schema.tables where table_schema = current_schema() and table_name = ?", table)
					&& !exists(c, "select 1 from information_schema.columns where table_schema = current_schema() and table_name = ? and column_name = 'user_id'", table)) {
				try (var st = c.createStatement()) {
					st.execute("alter table " + table + " add column user_id bigint");
					int n = st.executeUpdate("update " + table + " set user_id = " + TenantContext.LEGACY);
					st.execute("alter table " + table + " alter column user_id set not null");
					log.info("{}: user_id eklendi, {} eski satır gizlendi", table, n);
				}
			}
		}
		for (var e : LEGACY_UNIQUE.entrySet()) {
			try (var ps = c.prepareStatement("""
					select conname from pg_constraint
					where contype = 'u' and conrelid = to_regclass(?) and pg_get_constraintdef(oid) = ?
					""")) {
				ps.setString(1, e.getKey());
				ps.setString(2, e.getValue());
				try (var rs = ps.executeQuery(); var st = c.createStatement()) {
					while (rs.next()) {
						st.execute("alter table " + e.getKey() + " drop constraint \"" + rs.getString(1).replace("\"", "") + "\"");
						log.info("Eski benzersizlik kısıtı kaldırıldı: {} {}", e.getKey(), e.getValue());
					}
				}
			}
		}
	}

	private static boolean exists(Connection c, String sql, String arg) throws SQLException {
		try (var ps = c.prepareStatement(sql)) {
			ps.setString(1, arg);
			try (var rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}
}
