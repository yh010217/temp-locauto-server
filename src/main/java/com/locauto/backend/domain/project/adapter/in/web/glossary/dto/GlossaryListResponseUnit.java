package com.locauto.backend.domain.project.adapter.in.web.glossary.dto;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.application.dto.glossary.GlossaryListResultUnit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

public class GlossaryListResponseUnit {
	@Getter

	private String id;
	@Getter
	private String target;
	@Schema(
		description = "언어별 텍스트 (key: en, ko, jp 중 하나)",
		example = "{ \"en\": \"hello\", \"ko\": \"안녕하세요\" }"
	)
	@Getter
	private Map<String,String> texts;

	@Builder
	public GlossaryListResponseUnit(String id, String target, Map<String, String> glossaryTexts) {
		this.id = id;
		this.target = target;
		this.texts = glossaryTexts;
	}

	public static GlossaryListResponseUnit fromModel(GlossaryListResultUnit model) {
		return GlossaryListResponseUnit.builder()
			.id(model.getId())
			.target(model.getTarget())
			.glossaryTexts(model.getTexts())
			.build();
	}
}
