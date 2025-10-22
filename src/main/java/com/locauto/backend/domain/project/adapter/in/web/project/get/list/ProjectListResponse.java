package com.locauto.backend.domain.project.adapter.in.web.project.get.list;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ProjectListResponse {
	List<ProjectListResponseUnit> projectList;
}
