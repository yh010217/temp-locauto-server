package com.locauto.backend.domain.project.application.dto.project.create;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.change.domain.Version;

import lombok.Builder;
import lombok.Getter;

@Getter
public class NewProject {
	private String name;
	private Language baseLanguage;

	private String description;
	private Version version = Version.init();

	@Builder
	public NewProject(String name, Language baseLanguage,String description) {
		this.name = name;
		this.baseLanguage = baseLanguage;
		this.description = description;
	}
}
