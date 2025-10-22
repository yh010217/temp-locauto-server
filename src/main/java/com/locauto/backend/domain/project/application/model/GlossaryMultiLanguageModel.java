package com.locauto.backend.domain.project.application.model;

import java.util.Map;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class GlossaryMultiLanguageModel {
	private Map<Language, GlossaryOneLanguageModel> glossaries;
}
