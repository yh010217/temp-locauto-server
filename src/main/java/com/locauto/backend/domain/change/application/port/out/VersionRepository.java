package com.locauto.backend.domain.change.application.port.out;

import java.util.List;

import com.locauto.backend.domain.change.application.dto.VersionPair;
import com.locauto.backend.domain.change.domain.Version;
import com.locauto.backend.domain.project.domain.Project;

public interface VersionRepository {
	// Version getLatestVersionByProjectId(Long projectId);
	// Version getCurrentVersionByProjectId(Long projectId);
	VersionPair getLatestAndCurrentVersion(Long projectId);

	List<Version> getCurrentVersionsByProjects(List<Project> projectList);
}
