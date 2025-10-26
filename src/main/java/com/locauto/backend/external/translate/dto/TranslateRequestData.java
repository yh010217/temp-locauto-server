package com.locauto.backend.external.translate.dto;
import java.util.List;
import java.util.Map;

import com.locauto.backend.domain.asset.application.dto.table.localize.selected.ProjectInfoToLocalize;

import lombok.Builder;
import lombok.Getter;

@Getter
public class TranslateRequestData {
	private String brandDescription;
	private String targetLanguage;
	private String tone; // "neutral" 등 enum 값
	private List<SourceItem> sourceItems;

	@Builder
	public TranslateRequestData(String brandDescription, String targetLanguage, String tone, List<SourceItem> sourceItems) {
		this.brandDescription = brandDescription;
		this.targetLanguage = targetLanguage;
		this.tone = tone;
		this.sourceItems = sourceItems;
	}

	public static TranslateRequestData fromInfo(
		ProjectInfoToLocalize projectInfo,
		String targetLanguage,
		List<SourceItem> sourceItems
	) {
		return TranslateRequestData.builder()
			.brandDescription(projectInfo.getDescription())
			.targetLanguage(targetLanguage)
			.tone("neutral") // 고정값, 추후 확장 가능
			.sourceItems(sourceItems)
			.build();
	}

	public InputDataWithGlossary toInputDataWithGlossary(Map<String, String> glossaries) {
		return new InputDataWithGlossary(brandDescription, targetLanguage, tone, glossaries, sourceItems);
	}
}