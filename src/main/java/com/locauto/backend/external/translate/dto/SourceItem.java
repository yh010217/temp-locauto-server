package com.locauto.backend.external.translate.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
public class SourceItem {
	private String label;
	private String sourceText;
	private String tag;

	@Builder
	public SourceItem(String label, String sourceText, String tag) {
		this.label = label;
		this.sourceText = sourceText;
		this.tag = tag;
	}
}