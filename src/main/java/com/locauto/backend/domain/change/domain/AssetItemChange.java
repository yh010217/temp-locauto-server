package com.locauto.backend.domain.change.domain;

import com.locauto.backend.domain.asset.domain.AssetItem;

public class AssetItemChange {
	private final AssetItem oldItem;
	private final AssetItem newItem;

	public AssetItemChange(AssetItem oldItem, AssetItem newItem) {
		this.oldItem = oldItem;
		this.newItem = newItem;
	}

	public AssetItem getOldItem() {
		return oldItem;
	}

	public AssetItem getNewItem() {
		return newItem;
	}
}
