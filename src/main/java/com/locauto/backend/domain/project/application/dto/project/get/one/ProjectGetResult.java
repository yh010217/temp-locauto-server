package com.locauto.backend.domain.project.application.dto.project.get.one;

import java.time.LocalDateTime;
import java.util.List;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class ProjectGetResult {
	private Long id;
	private String name;
	private String description;
	private List<Language> targetLanguages;
	private LocalDateTime lastUpdatedAt;
	private int credit;
}
