package com.locauto.backend.domain.asset.adapter.in.web.localize.dto;

import java.util.Map;

import lombok.Builder;
import lombok.Getter;

@Getter
public class CliLocalizeResponse {
	private Map<String, TranslatedLabelResponseUnit> translated;
	private Map<String, String> failed;

	@Builder
	public CliLocalizeResponse(Map<String, TranslatedLabelResponseUnit> translated, Map<String, String> failed) {
		this.translated = translated;
		this.failed = failed;
	}
}
