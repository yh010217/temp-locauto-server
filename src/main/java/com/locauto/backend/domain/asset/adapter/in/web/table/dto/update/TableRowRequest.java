package com.locauto.backend.domain.asset.adapter.in.web.table.dto.update;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.Language;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;

import lombok.Setter;

@NoArgsConstructor
@Schema(description = "테이블 행 요청", example = "{\"translations\": {\"ko\": \"한글 번역\", \"en\": \"English translation\"}}")
public class TableRowRequest {

	@Setter
	@Schema(description = "언어별 번역")
	private Map<String,String> translations = new HashMap<>();

	public Map<Language,String> getNormalizedTranslations() {
		Map<Language,String> normalizedTranslations = new HashMap<>();
		for (Map.Entry<String, String> entry : translations.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			if (Language.isPresent(key)) {
				normalizedTranslations.put(Language.from(key), value);
			}else{
				throw new IllegalArgumentException("Invalid language code: " + key);
			}
		}
		return normalizedTranslations;
	}
}
