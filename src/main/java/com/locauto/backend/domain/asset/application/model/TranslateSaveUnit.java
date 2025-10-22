package com.locauto.backend.domain.asset.application.model;

import com.locauto.backend.common.enums.Language;

import lombok.Builder;
import lombok.Getter;

@Getter
public class TranslateSaveUnit {
	private Long assetId;
	private String label;
	private String translatedText;
	private Language targetLanguage;

	@Builder
	public TranslateSaveUnit(Long assetId, String label,String translatedText, Language targetLanguage) {
		this.assetId = assetId;
		this.label = label;
		this.translatedText = translatedText;
		this.targetLanguage = targetLanguage;
	}
}
