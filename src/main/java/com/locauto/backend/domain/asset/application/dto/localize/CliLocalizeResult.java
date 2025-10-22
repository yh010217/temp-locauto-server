package com.locauto.backend.domain.asset.application.dto.localize;

import java.util.ArrayList;
import java.util.List;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.LocalizeFailResultUnit;
import com.locauto.backend.domain.asset.application.model.TranslateLabelModel;

import lombok.Getter;

@Getter
public class CliLocalizeResult {
	private Integer statusCode;
	private List<TranslateLabelModel> translatedRows;
	public CliLocalizeResult(Integer statusCode, List<TranslateLabelModel> translatedRows) {
		this.statusCode = statusCode;
		this.translatedRows = translatedRows;
	}
	private List<LocalizeFailResultUnit> failedRows = new ArrayList<>();

	public void addFailedRow(String label, Language language, String sourceText) {
		this.failedRows.add(new LocalizeFailResultUnit(label, language, sourceText));
	}
}
