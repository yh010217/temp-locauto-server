package com.locauto.backend.domain.project.adapter.in.web.project.create;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class ProjectCreateResponse {
	private Long id;
	private String name;
	@JsonProperty("created_at")
	private LocalDateTime createdAt;
}
