package com.locauto.backend.domain.project.application.port.out;

import java.util.List;
import java.util.Optional;

import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.application.dto.model.UserModel;

public interface ProjectRepository {

	void updateRules(String rules, Project project);

	void updateProject(Project project);

	void deleteProject(Project project);

	List<Project> loadProjectsListByUserSupaUid(String supaUid);

	Optional<Project> loadEnableProjectByIdAndUserSupaUid(Long id, String supaUid);

	List<Project> loadProjectsListByUser(UserModel userModel);

	Optional<Project> getProjectByIdAndUser(Long projectId, UserModel user);

	void updateModifiedAtNow(Project project);

	Optional<Project> getProjectByIdNoSecure(Long projectId);
}
