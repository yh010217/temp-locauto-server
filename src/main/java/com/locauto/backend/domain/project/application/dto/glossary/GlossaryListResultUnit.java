package com.locauto.backend.domain.project.application.dto.glossary;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.application.model.GlossaryGetModel;

import lombok.Builder;
import lombok.Getter;

public class GlossaryListResultUnit {

	@Getter
	private String id;
	@Getter
	private String target;
	@Getter
	private Map<String,String> texts;

	@Builder
	private GlossaryListResultUnit(String id, String target, Map<Language, String> glossaryTexts) {
		this.id = id;
		this.target = target;
		this.texts = new HashMap<>();
		for (Map.Entry<Language, String> entry : glossaryTexts.entrySet()) {
			this.texts.put(entry.getKey().getCode(), entry.getValue());
		}
	}

	public static GlossaryListResultUnit fromModel(GlossaryGetModel model) {
		return GlossaryListResultUnit.builder()
			.id(model.getId())
			.target(model.getTarget())
			.glossaryTexts(model.getGlossaryTexts())
			.build();
	}
}
