package com.locauto.backend.domain.project.application.dto.project.get.list;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.locauto.backend.domain.change.domain.Version;
import com.locauto.backend.domain.project.domain.Project;

public class ProjectListResultMapper {
	public static ProjectListResult toProjectResult(List<Project> projectList) {
		List<ProjectListResultUnit> projectResultUnitList = new ArrayList<>();
		for (Project project : projectList) {
			projectResultUnitList.add(ProjectListResultUnit.builder()
				.id(project.getProjectId())
				.baseLanguage(project.getOriginalLanguage())
				.languages(project.getSupportLanguages())
				.name(project.getName())
				.lastUpdated(project.getLastUpdatedAt())
				.build());
		}
		return new ProjectListResult(projectResultUnitList);
	}
}
