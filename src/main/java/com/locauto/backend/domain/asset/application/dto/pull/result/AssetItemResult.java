package com.locauto.backend.domain.asset.application.dto.pull.result;

import java.util.Map;

import com.locauto.backend.common.enums.Language;

import lombok.Builder;
import lombok.Getter;

@Getter
public class AssetItemResult {

	private String label;
	private String route;
	private String tag;
	private Map<Language, String> translations;

	@Builder
	public AssetItemResult(String label, String route, String tag, Map<Language, String> translations) {
		this.label = label;
		this.route = route;
		this.tag = tag;
		this.translations = translations;
	}
}
