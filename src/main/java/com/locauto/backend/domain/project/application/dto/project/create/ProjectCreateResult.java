package com.locauto.backend.domain.project.application.dto.project.create;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class ProjectCreateResult {
	private Long id;
	private String name;
	private LocalDateTime createdAt;
}
