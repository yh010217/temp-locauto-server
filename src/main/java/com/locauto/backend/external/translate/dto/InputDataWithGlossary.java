package com.locauto.backend.external.translate.dto;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;

public class InputDataWithGlossary extends TranslateRequestData {
	@Getter
	@Setter
	private Map<String, String> glossaries;

	public InputDataWithGlossary(String brandDescription, String targetLanguage, String tone,
		Map<String, String> glossaries, List<SourceItem> sourceItems) {
		super(brandDescription, targetLanguage, tone, sourceItems);
		this.glossaries = glossaries;
	}
}
