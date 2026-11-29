package com.example.demo.common.tenant;

import org.hibernate.annotations.TenantId;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

/**
 * Bir kullanıcıya ait kayıt. {@code user_id} sütunu Hibernate tarafından kaydederken otomatik doldurulur ve
 * tüm sorgulara (id ile bulma dahil) otomatik eklenir; bir kullanıcı başkasının kaydını göremez, değiştiremez.
 * Hangi kullanıcının geçerli olduğu {@link TenantContext}'ten gelir.
 */
@MappedSuperclass
@Getter
public abstract class Owned {

	@TenantId
	@Column(name = "user_id", updatable = false)
	private Long userId;
}
