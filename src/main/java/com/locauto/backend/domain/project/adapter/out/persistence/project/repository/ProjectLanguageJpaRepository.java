package com.locauto.backend.domain.project.adapter.out.persistence.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectLanguageJpaEntity;

public interface ProjectLanguageJpaRepository extends JpaRepository<ProjectLanguageJpaEntity,Long> {
	List<ProjectLanguageJpaEntity> findByProjectIn(List<ProjectJpaEntity> projects);

	List<ProjectLanguageJpaEntity> findByProjectId(Long projectId);

	boolean existsByProjectIdAndLanguage(Long projectId, Language language);
}
