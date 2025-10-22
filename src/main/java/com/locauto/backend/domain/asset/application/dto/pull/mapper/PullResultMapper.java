package com.locauto.backend.domain.asset.application.dto.pull.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.pull.result.AssetItemResult;
import com.locauto.backend.domain.asset.application.dto.pull.result.MetaDataResult;
import com.locauto.backend.domain.asset.application.dto.pull.result.PullResult;
import com.locauto.backend.domain.asset.domain.AssetItem;
import com.locauto.backend.domain.asset.domain.Assets;
import com.locauto.backend.domain.project.domain.Project;

public class PullResultMapper {
	public static PullResult toPullResult(Assets assets, Project project, List<Language> languages) {
		MetaDataResult metaDataResult = new MetaDataResult(project.getOriginalLanguage(), languages);
		Map<String, AssetItem> assetItems = assets.getAssetItems();
		Map<String, AssetItemResult> assetItemResults = toAssetItemResults(assetItems);
		return new PullResult(metaDataResult,assetItemResults);
	}

	private static Map<String, AssetItemResult> toAssetItemResults(Map<String, AssetItem> assetItems) {
		Map<String, AssetItemResult> assetItemResults = new HashMap<>();
		for(Map.Entry<String, AssetItem> entry : assetItems.entrySet()){
			assetItemResults.put(entry.getKey(), toAssetItemResult(entry.getValue()));
		}
		return assetItemResults;
	}

	private static AssetItemResult toAssetItemResult(AssetItem assetItem) {
		return AssetItemResult.builder()
			.label(assetItem.getLabel())
			.route(assetItem.getRoute())
			.tag(assetItem.getTag())
			.translations(assetItem.getTranslations())
			.build();
	}

}
