package com.example.demo.bulletin;

import com.example.demo.common.tenant.Owned;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Bir günün bülteni. */
@Entity
@Table(name = "bulletins", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "date" }))
@Getter
@Setter
@NoArgsConstructor
public class Bulletin extends Owned {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate date;

	/** En üstteki "Günün özeti": kanalların kısa özetlerinin birleşimi. */
	@Column(columnDefinition = "text")
	private String overview;

	private Instant generatedAt = Instant.now();

	@OneToMany(mappedBy = "bulletin", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("position")
	private List<ChannelDigest> channels = new ArrayList<>();
}
