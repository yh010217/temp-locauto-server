package com.locauto.backend.domain.project.adapter.out.persistence.project.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectLanguageJpaEntity;
import com.locauto.backend.domain.project.application.port.out.ProjectLanguageRepository;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ProjectLanguageRepositoryAdapter implements ProjectLanguageRepository {
	private final ProjectJpaRepository projectJpaRepository;
	private final ProjectLanguageJpaRepository projectLanguageJpaRepository;
	@Override
	public List<Language> getProjectLanguagesByProject(Project project) {
		return projectLanguageJpaRepository.findByProjectId(project.getProjectId())
			.stream()
			.map(ProjectLanguageJpaEntity::getLanguage)
			.toList();
	}

	@Override
	public boolean isLanguageExists(Project project, Language language) {
		return projectLanguageJpaRepository.existsByProjectIdAndLanguage(project.getProjectId(), language);
	}

	@Override
	public void addLanguage(Project project, Language language) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		ProjectLanguageJpaEntity projectLanguageJpaEntity = ProjectLanguageJpaEntity.builder()
			.project(projectJpa).language(language)
			.build();
		projectLanguageJpaRepository.save(projectLanguageJpaEntity);
	}

	@Override
	public void addLanguages(List<Language> languages, Long projectId) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(projectId).get();
		List<ProjectLanguageJpaEntity> projectLanguageJpaEntities = languages.stream()
			.map(language -> ProjectLanguageJpaEntity.builder()
				.project(projectJpa).language(language)
				.build())
			.toList();
		projectLanguageJpaRepository.saveAll(projectLanguageJpaEntities);
	}
}
