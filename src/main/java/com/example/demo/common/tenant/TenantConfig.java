package com.example.demo.common.tenant;

import java.util.Map;

import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

/** Hibernate'e geçerli kullanıcıyı {@link TenantContext}'ten okumasını söyler. */
@Component
public class TenantConfig implements CurrentTenantIdentifierResolver<Long>, HibernatePropertiesCustomizer {

	@Override
	public Long resolveCurrentTenantIdentifier() {
		return TenantContext.current();
	}

	@Override
	public boolean validateExistingCurrentSessions() {
		return true;
	}

	@Override
	public boolean isRoot(Long tenantId) {
		return TenantContext.SYSTEM.equals(tenantId);
	}

	@Override
	public void customize(Map<String, Object> props) {
		props.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, this);
	}
}
