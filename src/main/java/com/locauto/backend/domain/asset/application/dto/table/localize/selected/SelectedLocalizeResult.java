package com.locauto.backend.domain.asset.application.dto.table.localize.selected;

import java.util.ArrayList;
import java.util.List;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.model.TranslateModel;

import lombok.Getter;

@Getter
public class SelectedLocalizeResult {
	private Integer statusCode;
	private List<TranslateModel> translatedRows;

	public SelectedLocalizeResult(Integer statusCode, List<TranslateModel> translatedRows) {
		this.statusCode = statusCode;
		this.translatedRows = translatedRows;
	}

	private List<LocalizeFailResultUnit> failedRows = new ArrayList<>();

	public void addFailedRow(String label, Language language, String sourceText) {
		this.failedRows.add(new LocalizeFailResultUnit(label, language, sourceText));
	}
}
