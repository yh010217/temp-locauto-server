package com.locauto.backend.domain.change.adapter.out.persistence.repository;


import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.common.exception.VersionNotFoundException;
import com.locauto.backend.domain.change.adapter.out.persistence.entity.VersionJpaEntity;
import com.locauto.backend.domain.change.adapter.out.persistence.mapper.VersionJpaMapper;
import com.locauto.backend.domain.change.application.dto.VersionPair;
import com.locauto.backend.domain.change.application.port.out.VersionRepository;
import com.locauto.backend.domain.change.domain.Version;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.repository.ProjectJpaRepository;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class VersionRepositoryAdapter implements VersionRepository {
	private final ProjectJpaRepository projectJpaRepository;
	private final VersionJpaRepository versionJpaRepository;

	@Override
	public VersionPair getLatestAndCurrentVersion(Long projectId) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(projectId)
			.orElseThrow(ProjectNotFoundException::new);
		VersionJpaEntity latestVersion
			= versionJpaRepository.findLatestVersion(projectId, PageRequest.of(0, 1))
			.stream().findFirst().orElseThrow(); // limit 0 1 이 없어서 이 방식 채택
		VersionJpaEntity currentVersion
			= versionJpaRepository.findByProjectAndVersionNumber(projectJpa,projectJpa.getVersionNumber())
			.orElseThrow(VersionNotFoundException::new);
		return new VersionPair(VersionJpaMapper.toDomain(latestVersion),
			VersionJpaMapper.toDomain(currentVersion));
	}

	@Override
	public List<Version> getCurrentVersionsByProjects(List<Project> projectList) {
		List<Long> projectIdList = projectList.stream().map(Project::getProjectId).toList();
		List<Integer> currentVersionList = projectList.stream().map(Project::getVersionNumber).toList();
		List<VersionJpaEntity> versionList
			= versionJpaRepository.findCurrentVersionsByProjects(projectIdList,currentVersionList);
		return versionList.stream().map(VersionJpaMapper::toDomainWithLastUpdated).toList();
	}
}
