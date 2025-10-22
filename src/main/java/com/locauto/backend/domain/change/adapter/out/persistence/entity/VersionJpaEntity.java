package com.locauto.backend.domain.change.adapter.out.persistence.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
@Table(name = "project_version",
	uniqueConstraints = {
		@UniqueConstraint(columnNames = {"project_id", "version_number"})
	}
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor
public class VersionJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "version_number", nullable = false)
	private Integer versionNumber;

	@Column(name = "previous_version_number")
	private Integer previousVersionNumber;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id")
	private ProjectJpaEntity project;

	@CreatedDate
	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@Builder
	public VersionJpaEntity(Integer versionNumber, Integer previousVersionNumber, ProjectJpaEntity project) {
		this.versionNumber = versionNumber;
		this.previousVersionNumber = previousVersionNumber;
		this.project = project;
	}
}
