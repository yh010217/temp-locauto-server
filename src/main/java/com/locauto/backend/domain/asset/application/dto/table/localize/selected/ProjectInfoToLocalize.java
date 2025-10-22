package com.locauto.backend.domain.asset.application.dto.table.localize.selected;

import java.util.List;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.application.model.GlossaryMultiLanguageModel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class ProjectInfoToLocalize {
	private String description;
	private String rules;
	private GlossaryMultiLanguageModel glossaries;
	private List<Language> languages;

	public boolean isGlossaryAvailable(Language targetLanguage) {
		return glossaries != null && glossaries.getGlossaries() != null
			&& glossaries.getGlossaries().get(targetLanguage) != null;
	}

	public Map<String, String> getGlossaryText(Language targetLanguage) {
		return glossaries.getGlossaries().get(targetLanguage).getGlossaryText();
	}
}
