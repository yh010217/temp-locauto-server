package com.locauto.backend.domain.asset.application.model;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class TranslateFailUnit {
	private String label;
	private Language targetLanguage;
	private String sourceText;
}
