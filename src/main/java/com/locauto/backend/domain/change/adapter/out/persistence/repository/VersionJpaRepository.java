package com.locauto.backend.domain.change.adapter.out.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locauto.backend.domain.change.adapter.out.persistence.entity.VersionJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;

public interface VersionJpaRepository extends JpaRepository<VersionJpaEntity,Long> {
	@Query("""
     SELECT v
     FROM VersionJpaEntity v
     WHERE v.project.id = :projectId
     ORDER BY v.versionNumber DESC
	""")
	List<VersionJpaEntity> findLatestVersion(Long projectId, Pageable pageable);

	@Query("""
    SELECT v
    FROM VersionJpaEntity v
    WHERE v.project = :project AND v.versionNumber = :versionNumber
""")
	Optional<VersionJpaEntity> findByProjectAndVersionNumber(
		@Param("project") ProjectJpaEntity project,
		@Param("versionNumber") Integer versionNumber
	);

	@Query("""
    SELECT v
    FROM VersionJpaEntity v
    WHERE v.project.id IN :projectIdList AND v.versionNumber IN :versionNumberList
""")
	List<VersionJpaEntity> findCurrentVersionsByProjects(
		@Param("projectIdList") List<Long> projectIdList,
		@Param("versionNumberList") List<Integer> versionNumberList
	);
}
