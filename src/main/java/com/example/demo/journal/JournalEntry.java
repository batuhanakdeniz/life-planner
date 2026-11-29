package com.example.demo.journal;

import com.example.demo.common.tenant.Owned;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Her gün için tek bir günlük kaydı. */
@Entity
@Table(name = "journal_entries", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "date" }))
@Getter
@Setter
@NoArgsConstructor
public class JournalEntry extends Owned {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate date;

	@Column(columnDefinition = "text")
	private String content;

	/** 1 (çok kötü) – 5 (harika). */
	private Integer mood;

	private Instant updatedAt = Instant.now();
}
