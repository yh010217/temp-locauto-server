package com.locauto.backend.domain.project.domain;

import com.locauto.backend.common.enums.Language;

public class MetaData {
	private Language originalLanguage;
	private int versionNumber;

	public MetaData(Language originalLanguage,int versionNumber) {
		this.originalLanguage = originalLanguage;
		this.versionNumber = versionNumber;
	}

	public int getVersionNumber() {
		return versionNumber;
	}

	public Language getOriginalLanguage() {
		return originalLanguage;
	}
}


/*
	public MetaData(String language,int versionId) {
		this.language = Language.from(language);
		this.versionId = versionId;
	}
*/