package com.locauto.backend.domain.project.adapter.in.web.glossary.dto;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.Language;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(
	description = "언어별 텍스트 (key: en, ko, jp 중 하나)",
	example = "{ \"glossary\": { \"en\": \"hello\", \"ko\": \"안녕하세요\" } }"
)
@NoArgsConstructor
public class GlossaryUpdateRequest {

	@Setter
	private Map<String,String> glossary = new HashMap<>();

	public Map<Language,String> getGlossary() {
		Map<Language, String> normalizedGlossary = new HashMap<>();
		for (Map.Entry<String, String> entry : glossary.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			if (Language.isPresent(key)) {
				normalizedGlossary.put(Language.from(key), value);
			}
		}
		return normalizedGlossary;
	}
}
