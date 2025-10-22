package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.row;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.localize.row.TranslatedRowResult;

import lombok.Getter;

import io.swagger.v3.oas.annotations.media.Schema;

public class TranslatedRowResponse {

	@Getter
	private Long id;
	@Schema(description = "번역된 ROW 의 번역된 값들",
		example = """
			{
				"en": "hello",
				"ko": "안녕하세요",
				"jp": "こんにちは"
			}""")
	@Getter
	private Map<String,String> translated;

	private TranslatedRowResponse(Long id,Map<Language, String> translations) {
		this.id = id;
		this.translated = new HashMap<>();
		for(Map.Entry<Language,String> translationEntry : translations.entrySet()){
			this.translated.put(translationEntry.getKey().getCode(),translationEntry.getValue());
		}
	}

	public static TranslatedRowResponse fromResult(TranslatedRowResult result) {
		return new TranslatedRowResponse(result.getId(),result.getTranslations());
	}
}
