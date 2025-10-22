package com.locauto.backend.domain.asset.adapter.in.web.push.dto.request;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.locauto.backend.common.enums.Language;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

public class AssetItemRequest {

	@Getter
	@Setter
	@NotBlank
	private String route;
	@Getter
	@Setter
	@NotBlank
	private String tag;
	private Map<String, String> translations = new HashMap<>();

	@JsonAnySetter
	public void addField(String key, String value) {
		if (!"route".equals(key) && !"tag".equals(key) && Language.isPresent(key)) {
			translations.put(key, value);
		}
	}

	public Map<String, String> getTranslations() {
		return translations;
	}
}
