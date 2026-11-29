package com.example.demo.auth;

import org.springframework.stereotype.Component;

import com.example.demo.common.tenant.TenantContext;
import com.example.demo.finance.statement.StatementService;

/** Yeni hesaba hazır verileri ekler (harcama sınıfları ve kuralları). */
@Component
class NewUserSetup {

	private final StatementService statements;

	NewUserSetup(StatementService statements) {
		this.statements = statements;
	}

	void setUp(long userId) {
		TenantContext.runAs(userId, statements::seedDefaultsIfEmpty);
	}
}
