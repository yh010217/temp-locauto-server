package com.locauto.backend.domain.project.application.dto.project.update;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ProjectUpdateCommand {
	private Long id;
	private String name;
}
