package com.locauto.backend.domain.asset.domain;

/** 혹시나 있을 Rollback 과 같은 경우에 사용할 version 별 차이 적용된 assets snapshot */
public class SnapshotAssets {
}

/*
	private final Version version;
	private final Map<String, Assets> assetMap;

	public SnapshotAssets(Version version, Map<String, Assets> assetMap) {
		this.version = version;
		this.assetMap = assetMap;
	}

	public void calculateDiff(SnapshotAssets other) {
		// void 로 두는 것도 안되고, 로직도 좀 짜야함
	}

	public Map<String, Assets> getAssetMap(){
		return assetMap; // 이번 건 수정할 수도 있어서 Collections.~~ 안함
	}

	public Assets getAssetByKey(String assetKey){
		return assetMap.get(assetKey);
	}

	public Set<String> getKeySet(){
		return assetMap.keySet();
	}

* */