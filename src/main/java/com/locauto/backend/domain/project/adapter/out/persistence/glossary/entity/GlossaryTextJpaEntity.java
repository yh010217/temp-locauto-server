package com.locauto.backend.domain.project.adapter.out.persistence.glossary.entity;

import com.locauto.backend.common.enums.Language;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
	name = "glossary_text",
	uniqueConstraints = @UniqueConstraint(columnNames = {"glossary_id", "language"})
)
@NoArgsConstructor
@Getter
public class GlossaryTextJpaEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 연관관계: glossary_id
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "glossary_id", nullable = false)
	private GlossaryJpaEntity glossary;


	@Enumerated(EnumType.STRING)
	@Column(name = "language", nullable = false, length = 20)
	private Language language;

	@Column(name = "glossary_text", nullable = false)
	@Setter
	private String glossaryText;

	@Builder
	public GlossaryTextJpaEntity(GlossaryJpaEntity glossary, Language language, String glossaryText) {
		this.glossary = glossary;
		this.language = language;
		this.glossaryText = glossaryText;
	}
}
