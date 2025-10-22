package com.locauto.backend.domain.project.application.model;

import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class GlossaryOneLanguageModel {
	/** key - target, value - glossary */
	private Map<String,String> glossaryText;
	public GlossaryOneLanguageModel() {
		this.glossaryText = new HashMap<>();
	}
	public void putGlossaryText(String target, String glossary) {
		this.glossaryText.put(target, glossary);
	}
}
