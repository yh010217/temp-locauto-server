package com.locauto.backend.domain.asset.domain;

import java.util.Collections;
import java.util.Map;

import com.locauto.backend.domain.project.domain.MetaData;

/** diff.json 에 대응되는 도메인 객체 */
public class Diff {
	private MetaData metaData;
	private Map<String, AssetItem> assetItems;

	public Diff(Map<String, AssetItem> assetItems) {
		this.assetItems = assetItems;
	}
	public Map<String, AssetItem> getAssetItems() {
		return Collections.unmodifiableMap(assetItems); // 읽기 전용 반환
	}

}


/*

	public AssetItem getAssetItemByLabel(String label) {
		return assetItems.get(label);
	}
*/
/*
	public MetaData getMetaData() {
		return metaData;
	}
*/
/*
	public int getVersionId(){
		return metaData.getVersionId();
	}
*/

