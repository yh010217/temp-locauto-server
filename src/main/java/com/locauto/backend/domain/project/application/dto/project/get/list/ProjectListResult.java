package com.locauto.backend.domain.project.application.dto.project.get.list;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ProjectListResult {
	List<ProjectListResultUnit> projectResults;
}
