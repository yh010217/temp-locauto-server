package com.locauto.backend.domain.project.application.dto.project.create;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class CreatedProject {
	private Long id;
	private LocalDateTime createdAt;
}
