package com.locauto.backend.domain.asset.application.dto.table.localize.row;

import java.util.List;

import com.locauto.backend.common.enums.Language;

import lombok.Builder;

public class RowLocalizeCommand {
	private Long id;
	private List<Language> languages;

	@Builder
	public RowLocalizeCommand(Long id, List<String> languages) {
		this.id = id;
		this.languages = languages.stream().map(Language::from).toList();
	}

	public Long getId() {
		return id;
	}

	public List<Language> getLanguages() {
		return languages;
	}
}
