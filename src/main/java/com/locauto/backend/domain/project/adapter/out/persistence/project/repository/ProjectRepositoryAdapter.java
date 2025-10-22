package com.locauto.backend.domain.project.adapter.out.persistence.project.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.locauto.backend.common.enums.ProjectStatus;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectLanguageJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.mapper.ProjectJpaMapper;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;
import com.locauto.backend.domain.user.adapter.out.persistence.repository.UserJpaRepository;
import com.locauto.backend.domain.user.application.dto.model.UserModel;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ProjectRepositoryAdapter implements ProjectRepository {
	private final UserJpaRepository userJpaRepository;
	private final ProjectJpaRepository projectJpaRepository;

	private final ProjectLanguageJpaRepository projectLanguageJpaRepository;

	@Override
	public void updateRules(String rules, Project project) {
		// 어차피 여기 들어온거면 project 는 이미 있고 1차 캐시에도 있음
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		projectJpa.setRules(rules);
		projectJpaRepository.save(projectJpa);
	}

	@Override
	public void updateProject(Project project) {
		// 여기까지 온 거면 무조건 있어서 온거임
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		projectJpa.setName(project.getName());
		projectJpaRepository.save(projectJpa); // 사실 트랜잭션때문에 알아서 저장되긴 하겠지만.. 뭐 명시적으로
	}

	@Override
	public void deleteProject(Project project) {
		// 여기까지 온 거면 무조건 있어서 온거임
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		projectJpa.setStatus(ProjectStatus.DELETED);
		projectJpaRepository.save(projectJpa);
	}

	@Override
	public List<Project> loadProjectsListByUserSupaUid(String supaUid) {
		List<ProjectJpaEntity> projectJpaList
			= projectJpaRepository.findActiveProjectByUserSupaUid(UUID.fromString(supaUid), ProjectStatus.ACTIVE);
		List<ProjectLanguageJpaEntity> projectLanguageJpaList
			= projectLanguageJpaRepository.findByProjectIn(projectJpaList);
		return ProjectJpaMapper.toDomainWithLanguage(projectJpaList, projectLanguageJpaList);
	}

	@Override
	public Optional<Project> loadEnableProjectByIdAndUserSupaUid(Long id, String supaUid) {
		Optional<ProjectJpaEntity> projectJpaEntity
			= projectJpaRepository.findByIdAndUserSupaUid(id, UUID.fromString(supaUid), ProjectStatus.ACTIVE);
		return projectJpaEntity.map(ProjectJpaMapper::toDomainWithoutUser);
	}

	@Override
	public List<Project> loadProjectsListByUser(UserModel userModel) {
		UserJpaEntity userJpa = userJpaRepository.findById(userModel.getId()).get();// 있으니까 넘어옴
		List<ProjectJpaEntity> projectJpaList
			= projectJpaRepository.findActiveProjectByUser(userJpa, ProjectStatus.ACTIVE);
		List<ProjectLanguageJpaEntity> projectLanguageJpaList
			= projectLanguageJpaRepository.findByProjectIn(projectJpaList);
		return ProjectJpaMapper.toDomainWithLanguage(projectJpaList, projectLanguageJpaList);
	}

	@Override
	public Optional<Project> getProjectByIdAndUser(Long projectId, UserModel user) {
		Optional<ProjectJpaEntity> projectJpaEntity
			= projectJpaRepository.findByIdAndUserId(projectId, user.getId(), ProjectStatus.ACTIVE);
		return projectJpaEntity.map(ProjectJpaMapper::toDomainWithoutUser);
	}

	@Override
	public void updateModifiedAtNow(Project project) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(project.getProjectId()).get();
		projectJpa.setLastModifiedAt(LocalDateTime.now());
		projectJpaRepository.save(projectJpa);
	}

	@Override
	public Optional<Project> getProjectByIdNoSecure(Long projectId) {
		return projectJpaRepository.findById(projectId).map(ProjectJpaMapper::toDomainWithoutUser);
	}

}
