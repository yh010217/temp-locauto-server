package com.locauto.backend.domain.project.adapter.in.web.project.get.list;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class ProjectListResponseUnit {
	private String name;
	private Long id;
	@JsonProperty("last_updated")
	private LocalDateTime lastUpdated;

	@Schema(type = "array",allowableValues = {"en", "ko", "jp"})
	private List<String> languages;

	@Schema(allowableValues = {"en", "ko", "jp"})
	@JsonProperty("base_language")
	private String baseLanguage;
}
