package com.locauto.backend.domain.change.domain;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.locauto.backend.domain.asset.domain.AssetItem;
import com.locauto.backend.domain.asset.domain.Diff;

public class Change {
	private final Map<String, AssetItem> addedItems;
	private final Map<String,AssetItemChange> modifiedItems;
	private final Map<String,AssetItem> deletedItems;

	public Change(Map<String, AssetItem> addedItems, Map<String, AssetItemChange> modifiedItems,
		Map<String, AssetItem> deletedItems) {
		this.addedItems = addedItems;
		this.modifiedItems = modifiedItems;
		this.deletedItems = deletedItems;
	}

	public static Change fromFirstPush(Diff diff) {
		return new Change(new HashMap<>(diff.getAssetItems()),Collections.emptyMap(),Collections.emptyMap());
	}

	public Map<String, AssetItem> getAddedItems() {
		return Collections.unmodifiableMap(addedItems);
	}

	public Map<String, AssetItemChange> getModifiedItems() {
		return Collections.unmodifiableMap(modifiedItems);
	}

	public Map<String, AssetItem> getDeletedItems() {
		return Collections.unmodifiableMap(deletedItems);
	}

}
