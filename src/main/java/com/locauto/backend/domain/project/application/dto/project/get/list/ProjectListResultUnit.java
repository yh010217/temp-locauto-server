package com.locauto.backend.domain.project.application.dto.project.get.list;

import java.time.LocalDateTime;
import java.util.List;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class ProjectListResultUnit {
	private String name;
	private Long id;
	private LocalDateTime lastUpdated;
	private List<Language> languages;
	private Language baseLanguage;
}
