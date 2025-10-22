package com.locauto.backend.domain.asset.application.dto.pull.result;

import java.util.Map;

import lombok.Getter;

@Getter
public class PullResult {
	MetaDataResult meta;
	Map<String, AssetItemResult> assetItems;

	public PullResult(MetaDataResult meta, Map<String, AssetItemResult> assetItems) {
		this.meta = meta;
		this.assetItems = assetItems;
	}
}
