package com.locauto.backend.temp.localize.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.common.enums.PendingType;

public interface PendingJpaRepository extends JpaRepository<PendingJpaEntity, String> {
	boolean existsByProjectAndType(ProjectJpaEntity projectJpa, PendingType pending);

	Optional<PendingJpaEntity> findByJobId(String jobId);

	boolean existsByProjectAndJobIdAndType(ProjectJpaEntity projectJpa, String jobId, PendingType type);
}
