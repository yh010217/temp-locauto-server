package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.locauto.backend.common.enums.Language;

public class SelectedLocalizeResponseUnit {
	@JsonAnyGetter
	Map<String,String> translated;
	public SelectedLocalizeResponseUnit(Map<Language,String> languageTranslated) {
		translated = new HashMap<>();
		for(Map.Entry<Language,String> entry : languageTranslated.entrySet()) {
			this.translated.put(entry.getKey().getCode(), entry.getValue());
		}
	}
}
