package com.locauto.backend.domain.project.application.model;

import java.util.Map;

import com.locauto.backend.common.enums.Language;

import lombok.Builder;
import lombok.Getter;

public class GlossaryGetModel {

	@Getter
	private String id;
	@Getter
	private String target;
	@Getter
	private Map<Language,String> glossaryTexts;

	@Builder
	public GlossaryGetModel(String id, String target, Map<Language, String> glossaryTexts) {
		this.id = id;
		this.target = target;
		this.glossaryTexts = glossaryTexts;
	}
}
