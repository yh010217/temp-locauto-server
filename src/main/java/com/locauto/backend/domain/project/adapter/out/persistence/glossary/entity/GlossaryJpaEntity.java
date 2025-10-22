package com.locauto.backend.domain.project.adapter.out.persistence.glossary.entity;

import java.util.UUID;

import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "glossary",
	uniqueConstraints = {
		@UniqueConstraint(
			name = "uk_project_target",
			columnNames = {"project_id", "target_text"}
		)
	})
@Getter
@NoArgsConstructor
public class GlossaryJpaEntity {

	@Id
	@Column(nullable = false, updatable = false)
	private String id;

	@Column(name = "target_text", nullable = false)
	private String targetText;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "project_id", nullable = false)
	private ProjectJpaEntity project;

	@Builder
	public GlossaryJpaEntity(String id,String targetText, ProjectJpaEntity project) {
		this.id = id;
		this.targetText = targetText;
		this.project = project;
	}
	@PrePersist
	public void prePersist() {
		if (id == null) {
			id = UUID.randomUUID().toString(); // UUID를 자동 생성하여 설정
		}
	}
}
