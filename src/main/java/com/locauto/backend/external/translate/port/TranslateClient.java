package com.locauto.backend.external.translate.port;

import java.util.List;
/*
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.model.AssetItemToTranslateModel;
import com.locauto.backend.domain.project.application.model.GlossaryMultiLanguageModel;
*/
import com.locauto.backend.external.translate.dto.TranslateRequestData;

public interface TranslateClient {
/*
	Map<Language, String> translateSelected(
		Map<Language, List<AssetItemToTranslateModel>> assetItemsToTranslate
		, String description, String rules, List<Language> targetLanguages, GlossaryMultiLanguageModel glossaries);
*/
	List<String> translate(List<TranslateRequestData> requestList);
}
