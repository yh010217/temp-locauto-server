package com.locauto.backend.domain.project.adapter.in.web.glossary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locauto.backend.domain.project.adapter.out.persistence.glossary.entity.GlossaryJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;

public interface GlossaryJpaRepository extends JpaRepository<GlossaryJpaEntity, String> {

	List<GlossaryJpaEntity> findByProject(ProjectJpaEntity projectJpa);

	Optional<GlossaryJpaEntity> findByIdAndProject(String glossaryId, ProjectJpaEntity project);

}
