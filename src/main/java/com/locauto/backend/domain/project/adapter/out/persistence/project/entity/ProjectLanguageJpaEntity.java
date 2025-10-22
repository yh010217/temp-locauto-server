package com.locauto.backend.domain.project.adapter.out.persistence.project.entity;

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

@Entity
@Table(name="project_language",
uniqueConstraints = {
		@UniqueConstraint(columnNames = {"project_id", "language"})
	}
)
@Getter
@NoArgsConstructor
public class ProjectLanguageJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id")
	private ProjectJpaEntity project;

	@Enumerated(EnumType.STRING)
	@Column(name = "language", length = 10, nullable = false)
	private Language language;

	@Builder
	public ProjectLanguageJpaEntity(ProjectJpaEntity project, Language language) {
		this.project = project;
		this.language = language;
	}
}
