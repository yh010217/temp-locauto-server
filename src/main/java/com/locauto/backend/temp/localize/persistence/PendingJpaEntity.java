package com.locauto.backend.temp.localize.persistence;

import java.util.UUID;

import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.common.enums.PendingType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pending")
@Getter
@NoArgsConstructor
public class PendingJpaEntity {

	@Id
	private String id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id")
	private ProjectJpaEntity project;

	@Column(name = "job_id", nullable = false)
	private String jobId;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	@Setter
	private PendingType type;

	@PrePersist
	public void assignId() {
		if (this.id == null) this.id = UUID.randomUUID().toString();
	}

	@Builder
	public PendingJpaEntity(ProjectJpaEntity project, String jobId, PendingType type) {
		this.project = project;
		this.jobId = jobId;
		this.type = type;
	}
}
