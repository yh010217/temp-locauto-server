package com.locauto.backend.domain.asset.application.model;

import lombok.Builder;
import lombok.Getter;

@Getter
public class AssetItemModel {
	private final Long id;

	private final Long projectId;
	private final String label;
	private final String route;
	private final String tag;
	private final boolean enabled;

	@Builder
	public AssetItemModel(Long id, Long projectId, String label, String route, String tag, boolean enabled) {
		this.id = id;
		this.projectId = projectId;
		this.label = label;
		this.route = route;
		this.tag = tag;
		this.enabled = enabled;
	}
}
