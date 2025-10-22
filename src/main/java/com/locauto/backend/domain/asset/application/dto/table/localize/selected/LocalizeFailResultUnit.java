package com.locauto.backend.domain.asset.application.dto.table.localize.selected;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LocalizeFailResultUnit {
	private String label;
	private Language failedLanguage;
	private String sourceText;
}
