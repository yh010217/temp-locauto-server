package com.locauto.backend.domain.asset.adapter.in.web.pull.dto;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.locauto.backend.common.enums.Language;

import lombok.Builder;
import lombok.Getter;

public class AssetItemResponse {

	@Getter
	private String label;
	@Getter
	private String route;
	@Getter
	private String tag;
	private Map<String, String> translations;

	@JsonAnyGetter
	public Map<String, String> getTranslations() {
		return translations;
	}

	@Builder
	public AssetItemResponse(String label, String route, String tag, Map<Language, String> translations) {
		this.label = label;
		this.route = route;
		this.tag = tag;
		this.translations = new HashMap<>();
		for(Map.Entry<Language,String> translationEntry : translations.entrySet()){
			this.translations.put(translationEntry.getKey().getCode(),translationEntry.getValue());
		}
	}
}
