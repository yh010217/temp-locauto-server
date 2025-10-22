package com.locauto.backend.domain.asset.application.dto.pull.result;

import java.util.List;

import com.locauto.backend.common.enums.Language;

import lombok.Getter;

@Getter
public class MetaDataResult {

	private final Language originalLanguage;
	private final List<Language> languages;
	// private final int versionNumber;

	// public MetaDataResult(Language language, int versionNumber) {
	public MetaDataResult(Language originalLanguage, List<Language> languages) {
		this.originalLanguage = originalLanguage;
		this.languages = languages;
	}
}
