package com.locauto.backend.domain.project.application.port.in;

import com.locauto.backend.domain.project.application.dto.project.create.ProjectCliCreateCommand;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCliCreateResult;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCreateCommand;
import com.locauto.backend.domain.project.application.dto.project.create.ProjectCreateResult;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResult;
import com.locauto.backend.domain.project.application.dto.project.get.one.ProjectGetResult;
import com.locauto.backend.domain.project.application.dto.project.update.ProjectUpdateCommand;

public interface ProjectUseCase {
	ProjectListResult getProjectList(String sub);

	ProjectCreateResult createProject(ProjectCreateCommand command, String supaUid);

	void updateProject(ProjectUpdateCommand command, String supaUid);

	void softDelete(Long id, String supaUid);

	ProjectGetResult getProjectById(Long id, String supaUid);

	ProjectCliCreateResult createProjectByCli(ProjectCliCreateCommand createCommand, String accountKey);
}
