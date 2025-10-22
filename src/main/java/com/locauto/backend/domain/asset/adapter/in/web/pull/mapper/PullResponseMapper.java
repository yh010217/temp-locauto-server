package com.locauto.backend.domain.asset.adapter.in.web.pull.mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.in.web.pull.dto.AssetItemResponse;
import com.locauto.backend.domain.asset.adapter.in.web.pull.dto.MetaDataResponse;
import com.locauto.backend.domain.asset.adapter.in.web.pull.dto.PullResponse;
import com.locauto.backend.domain.asset.application.dto.pull.result.AssetItemResult;
import com.locauto.backend.domain.asset.application.dto.pull.result.MetaDataResult;
import com.locauto.backend.domain.asset.application.dto.pull.result.PullResult;

public class PullResponseMapper {
	public static PullResponse toResponse(PullResult result) {
		MetaDataResult metaResult = result.getMeta();
		MetaDataResponse metaDataResponse
			= new MetaDataResponse(metaResult.getOriginalLanguage(),languagesToStrings(metaResult.getLanguages()));
			// new MetaDataResponse(metaResult.getLanguage(), metaResult.getVersionNumber());
		Map<String, AssetItemResponse> assetItemResponses =
			toAssetItemResponses(result.getAssetItems());

		return new PullResponse(metaDataResponse, assetItemResponses);
	}
	private static List<String> languagesToStrings(List<Language> languages) {
		return languages.stream()
			.map(Language::getCode)
			.toList();
	}
	private static Map<String, AssetItemResponse> toAssetItemResponses(Map<String, AssetItemResult> assetItemResults) {
		Map<String,AssetItemResponse> assetItemResponses = new HashMap<>();
		for(Map.Entry<String,AssetItemResult> entry : assetItemResults.entrySet()){
			assetItemResponses.put(entry.getKey(),toAssetItemResponse(entry.getValue()));
		}
		return assetItemResponses;
	}

	private static AssetItemResponse toAssetItemResponse(AssetItemResult assetItemResult) {
		return AssetItemResponse.builder()
			.label(assetItemResult.getLabel())
			.route(assetItemResult.getRoute())
			.tag(assetItemResult.getTag())
			.translations(assetItemResult.getTranslations())
			.build();
	}
}
