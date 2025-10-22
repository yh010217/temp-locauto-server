package com.locauto.backend.domain.change.adapter.out.persistence.entity;

import com.locauto.backend.common.enums.ChangeStatus;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.AssetItemJpaEntity;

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
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "asset_change")
@NoArgsConstructor
@Getter
public class ChangeJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 127)
	private String label; // 변화 추적을 꼭 join 까지 해야하나 싶음. 변하는 값도 아닌데

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name="asset_item_id")
	private AssetItemJpaEntity assetItem;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "previous_asset_item_id")
	private AssetItemJpaEntity previousAssetItem; //modified 일때만 사용

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "version_id")
	private VersionJpaEntity version;

	@Enumerated(EnumType.STRING)
	@Column(name = "change_status", length = 10, nullable = false)
	private ChangeStatus changeStatus;

	@Builder
	public ChangeJpaEntity(String label, AssetItemJpaEntity assetItem, AssetItemJpaEntity previousAssetItem,
		VersionJpaEntity version, ChangeStatus changeStatus) {
		this.label = label;
		this.assetItem = assetItem;
		this.previousAssetItem = previousAssetItem;
		this.version = version;
		this.changeStatus = changeStatus;
	}
}
