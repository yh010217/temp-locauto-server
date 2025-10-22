package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected;

import com.locauto.backend.domain.asset.application.dto.table.localize.selected.LocalizeFailResultUnit;

import lombok.Builder;
import lombok.Getter;

@Getter
public class SelectedLocalizeFailUnit {
	private String label;
	private String sourceText;

	@Builder
	public SelectedLocalizeFailUnit(String label, String sourceText) {
		this.label = label;
		this.sourceText = sourceText;
	}

	public SelectedLocalizeFailUnit(LocalizeFailResultUnit unit) {
		this.label = unit.getLabel();
		this.sourceText = unit.getSourceText();
	}
}
