package com.locauto.backend.domain.project.adapter.out.persistence.project.repository;

import org.springframework.stereotype.Repository;

import com.locauto.backend.common.enums.ProjectStatus;
import com.locauto.backend.domain.change.adapter.out.persistence.entity.VersionJpaEntity;
import com.locauto.backend.domain.change.adapter.out.persistence.repository.VersionJpaRepository;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectLanguageJpaEntity;
import com.locauto.backend.domain.project.application.dto.project.create.CreatedProject;
import com.locauto.backend.domain.project.application.dto.project.create.NewProject;
import com.locauto.backend.domain.project.application.port.out.NewProjectRepository;
import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;
import com.locauto.backend.domain.user.adapter.out.persistence.repository.UserJpaRepository;
import com.locauto.backend.domain.user.domain.User;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class NewProjectRepositoryAdapter implements NewProjectRepository {
	private final ProjectJpaRepository projectJpaRepository;
	private final VersionJpaRepository versionJpaRepository;
	private final ProjectLanguageJpaRepository projectLanguageJpaRepository;
	private final UserJpaRepository userJpaRepository;

	@Override
	public CreatedProject createNewProject(NewProject newProject, User user) {
		UserJpaEntity userJpa = userJpaRepository.findById(user.getId()).get();
		ProjectJpaEntity projectJpa = ProjectJpaEntity.builder()
			.name(newProject.getName()).description(newProject.getDescription())
			.originalLanguage(newProject.getBaseLanguage())
			.user(userJpa)
			.versionNumber(newProject.getVersion().getVersionNumber())
			.credit(0)
			.status(ProjectStatus.ACTIVE)
			.build();
		projectJpaRepository.save(projectJpa);
		ProjectLanguageJpaEntity projectLanguageJpa = new ProjectLanguageJpaEntity(projectJpa,newProject.getBaseLanguage());
		projectLanguageJpaRepository.save(projectLanguageJpa);
		VersionJpaEntity versionJpa = VersionJpaEntity.builder()
			.project(projectJpa)
			.versionNumber(newProject.getVersion().getVersionNumber())
			.previousVersionNumber(newProject.getVersion().getPreviousVersionNumber())
			.build();
		versionJpaRepository.save(versionJpa);
		return CreatedProject.builder()
			.id(projectJpa.getId())
			.createdAt(versionJpa.getCreatedAt())
			.build();
	}
}
