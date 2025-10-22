package com.locauto.backend.domain.project.application.dto.project.create;

import java.util.List;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ProjectCliCreateCommand {


	private String name;

	private Language baseLanguage;

	private String description;
	private List<Language> targetLanguages;

}
