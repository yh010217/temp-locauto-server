package com.locauto.backend.domain.project.adapter.in.web.project.get.one;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ProjectGetResponse {
	private Long id;
	private String name;
	private String description;

	@Schema(allowableValues = {"en", "ko", "jp"})
	private List<String> targetLanguages;
	private LocalDateTime lastUpdatedAt;
	private int credit;
	@Builder
	public ProjectGetResponse(Long id, String name, String description, List<String> targetLanguages,
		LocalDateTime lastUpdatedAt, int credit) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.targetLanguages = targetLanguages;
		this.lastUpdatedAt = lastUpdatedAt;
		this.credit = credit;
	}
}
