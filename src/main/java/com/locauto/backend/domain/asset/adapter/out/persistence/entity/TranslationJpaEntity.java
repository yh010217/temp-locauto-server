package com.locauto.backend.domain.asset.adapter.out.persistence.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.locauto.backend.common.enums.Language;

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
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "translation")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor
public class TranslationJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Enumerated(EnumType.STRING)
	@Column(length = 10, nullable = false)
	private Language language;
	@Column(nullable = false)
	@Setter
	private String translated;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "asset_item_id")
	private AssetItemJpaEntity assetItem;

	@CreatedDate
	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	@Setter
	private Boolean enabled;

	@Builder
	public TranslationJpaEntity(Language language, String translated, AssetItemJpaEntity assetItem) {
		this.language = language;
		this.translated = translated;
		this.assetItem = assetItem;
		this.enabled = true;
	}
}
