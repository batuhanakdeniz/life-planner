package com.example.demo.finance;

import com.example.demo.common.tenant.Owned;
import java.math.BigDecimal;
import java.time.Instant;

import com.example.demo.finance.market.PriceSource;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Alınıp satılan bir yatırım aracı: ör. Gram altın (TRY), USD (TRY), AAPL (USD). */
@Entity
@Table(name = "assets", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "symbol" }))
@Getter
@Setter
@NoArgsConstructor
public class Asset extends Owned {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Kısa kod; ileride anlık fiyat kaynağıyla eşleştirmek için kullanılacak (ör. "GRAM_ALTIN", "USD", "THYAO"). */
	@Column(nullable = false, length = 32)
	private String symbol;

	@Column(nullable = false)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private AssetType type;

	/** Fiyatın hangi para biriminde ifade edildiği. Yalnızca TRY veya USD. */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 3)
	private Currency priceCurrency = Currency.TRY;

	/** Miktar birimi, ör. "gr", "adet", "lot", "$". */
	@Column(length = 16)
	private String unit;

	/** Elle girilen (ileride otomatik güncellenecek) güncel birim fiyat. */
	@Column(precision = 24, scale = 8)
	private BigDecimal currentPrice;

	private Instant priceUpdatedAt;

	/** Fiyatın kaynağı; null ise başlangıçta önerilen kaynak atanır. */
	@Enumerated(EnumType.STRING)
	@Column(length = 16)
	private PriceSource priceSource;

	/** Kaynaktaki karşılığı: Truncgil anahtarı ("gram-altin") ya da Yahoo sembolü ("THYAO.IS"). */
	@Column(length = 64)
	private String sourceSymbol;

	/** Son otomatik güncellemede alınan hata (başarılıysa null). */
	@Column(length = 300)
	private String priceError;

	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();
}
