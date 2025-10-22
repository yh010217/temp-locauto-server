package com.locauto.backend.domain.project.application.port.out;

import com.locauto.backend.domain.project.application.dto.project.create.CreatedProject;
import com.locauto.backend.domain.project.application.dto.project.create.NewProject;
import com.locauto.backend.domain.user.domain.User;

public interface NewProjectRepository {
	CreatedProject createNewProject(NewProject newProject, User user);
}
