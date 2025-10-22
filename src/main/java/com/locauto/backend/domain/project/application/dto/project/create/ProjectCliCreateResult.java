package com.locauto.backend.domain.project.application.dto.project.create;

import java.time.LocalDateTime;
import java.util.List;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class ProjectCliCreateResult {
	private Long id;
	private String name;
	private Language baseLanguage;
	private List<Language> languages;
	private LocalDateTime createdAt;

	public String getStrBaseLanguage() {
		return baseLanguage.getCode();
	}

	public List<String> getStrLanguages() {
		return languages.stream()
			.map(Language::getCode)
			.toList();
	}
}
