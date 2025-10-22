package com.locauto.backend.domain.project.adapter.out.persistence.project.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.enums.ProjectStatus;
import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "project")
@Getter
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name="user_id")
	private UserJpaEntity user;

	@Column(name="version_number")
	@Setter
	private Integer versionNumber;

	@Enumerated(EnumType.STRING)
	@Column(name = "original_language", length = 10, nullable = false)
	private Language originalLanguage;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 10)
	@Setter
	private ProjectStatus status;

	@Setter
	@Column(nullable = false)
	@Builder.Default
	private String rules = "";

	@Column(name = "project_name",nullable = false)
	@Setter
	private String name;

	@LastModifiedDate
	@Column(name="last_modified_at", nullable = false)
	@Setter
	private LocalDateTime lastModifiedAt;

	@Column(nullable = false)
	private Integer credit;

	@Column(nullable = false)
	@Builder.Default
	private String description="";
}
