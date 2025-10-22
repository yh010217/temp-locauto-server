package com.locauto.backend.domain.asset.application.model;

import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.localize.row.TranslatedRowResult;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TranslateModel {
	private Long id;
	private Map<Language,String> translations;

	public static TranslateModel fromResult(TranslatedRowResult result) {
		return new TranslateModel(result.getId(), result.getTranslations());
	}
}
