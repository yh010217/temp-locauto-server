package com.locauto.backend.domain.project.application.dto.project.create;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ProjectCreateCommand {

	private String name;

	private Language baseLanguage;

	private String description;

}
