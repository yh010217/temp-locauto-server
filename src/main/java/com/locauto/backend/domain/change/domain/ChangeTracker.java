package com.locauto.backend.domain.change.domain;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.locauto.backend.domain.asset.domain.AssetItem;
import com.locauto.backend.domain.asset.domain.Assets;
import com.locauto.backend.domain.asset.domain.Diff;

/** Assets 와 Diff 의 변화를 추적하는 static 계산기*/
public class ChangeTracker {

	public static Change trackChange(Assets assets, Diff diff){

		Map<String, AssetItem> baseMap = assets.getAssetItems();
		Map<String, AssetItem> newMap = diff.getAssetItems();

		Map<String,AssetItem> addedMap = new HashMap<>();
		Map<String,AssetItem> deletedMap = new HashMap<>();
		Map<String,AssetItemChange> modifiedMap = new HashMap<>();


		for(Map.Entry<String,AssetItem> newEntry : newMap.entrySet()){
			String newKey = newEntry.getKey();
			AssetItem newItem = newEntry.getValue();
			if(!baseMap.containsKey(newKey)){
				// 추가 판단
				addedMap.put(newKey,newItem);
			}else{
				//수정 판단
				AssetItem baseItem = baseMap.get(newKey);
				if (!Objects.equals(baseItem, newItem)) {
					modifiedMap.put(newKey,new AssetItemChange(baseItem,newItem));
				}
			}
		}
		// 삭제 판단
		for (Map.Entry<String,AssetItem> baseEntry : baseMap.entrySet()) {
			if (!newMap.containsKey(baseEntry.getKey())) {
				deletedMap.put(baseEntry.getKey(),baseEntry.getValue());
			}
		}
		return new Change(addedMap,modifiedMap,deletedMap);
	}

}