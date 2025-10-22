package com.locauto.backend.domain.asset.adapter.out.persistence.entity;

import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "asset_item")
@Getter
@NoArgsConstructor
public class AssetItemJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id")
	private ProjectJpaEntity project;

	@Column(length = 127)
	private String label;

	@Column(length = 255)
	private String route;
	@Column(length = 127)
	private String tag;

	@Column(nullable = false)
	@Setter
	private boolean enabled;

	@Builder
	public AssetItemJpaEntity(ProjectJpaEntity project, String label, String route, String tag, boolean enabled) {
		this.project = project;
		this.label = label;
		this.route = route;
		this.tag = tag;
		this.enabled = enabled;
	}
}
