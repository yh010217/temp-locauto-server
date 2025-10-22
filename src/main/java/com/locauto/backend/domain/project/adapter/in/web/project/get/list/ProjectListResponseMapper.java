package com.locauto.backend.domain.project.adapter.in.web.project.get.list;

import java.util.ArrayList;
import java.util.List;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResult;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResultUnit;

public class ProjectListResponseMapper {
	public static ProjectListResponse toResponse(ProjectListResult projectResult) {
		List<ProjectListResponseUnit> responseUnitList = new ArrayList<>();
		for (ProjectListResultUnit resultUnit : projectResult.getProjectResults()) {
			responseUnitList.add(ProjectListResponseUnit.builder()
				.id(resultUnit.getId())
				.languages(resultUnit.getLanguages().stream().map(Language::getCode).toList())
				.baseLanguage(resultUnit.getBaseLanguage().getCode())
				.name(resultUnit.getName())
				.lastUpdated(resultUnit.getLastUpdated())
				.build());
		}
		return new ProjectListResponse(responseUnitList);
	}
}
