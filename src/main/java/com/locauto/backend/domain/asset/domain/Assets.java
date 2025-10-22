package com.locauto.backend.domain.asset.domain;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** asset item 의 집합과 같은 역할 */
public class Assets {
	private Map<String, AssetItem> assetItems;

	public Assets() {
		assetItems = new HashMap<>();
	}

	public Assets(Map<String, AssetItem> assetItems) {
		this.assetItems = new HashMap<>(assetItems);
	}

	public Map<String, AssetItem> getAssetItems() {
		return Collections.unmodifiableMap(assetItems); // 읽기 전용 반환
	}
}

/*
	public static Assets create(Diff diff) {
		return new Assets(diff.getAssetItems());
	}
*/

/* 아마도 version 에 따라 snapshot 만들어 줄 때 필요할 듯
	public void apply(Change change) {
		//삭제
		change.getDeletedItems().keySet().forEach(assetItems::remove);
		//추가
		change.getAddedItems().forEach(assetItems::put);

		// 수정 : Change 에서 이전 상태를 알고 있기 때문에 Assets 자체는 하드하게 바꾸기
		Set<String> modifiedLabels = change.getModifiedItems().keySet();
		for (String label : modifiedLabels) {
			this.assetItems.put(label, change.getModifiedItems().get(label).getNewItem());
		}
	}
*/

