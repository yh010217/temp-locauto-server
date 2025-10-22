package com.locauto.backend.domain.project.adapter.in.web.project.create;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class ProjectCliCreateResponse {
	private Long id;
	private String name;
	@JsonProperty("base_language")
	private String baseLanguage;
	@JsonProperty("target_languages")
	private List<String> targetLanguages;
	@JsonProperty("created_at")
	private LocalDateTime createdAt;
}

