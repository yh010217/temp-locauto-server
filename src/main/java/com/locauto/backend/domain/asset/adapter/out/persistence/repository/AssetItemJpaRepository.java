package com.locauto.backend.domain.asset.adapter.out.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locauto.backend.domain.asset.adapter.out.persistence.entity.AssetItemJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;

public interface AssetItemJpaRepository extends JpaRepository<AssetItemJpaEntity, Long> {
	@Query("""
		    SELECT ai
		    FROM AssetItemJpaEntity ai
		    WHERE ai.project.id = :projectId
		""")
	List<AssetItemJpaEntity> findPageByProjectId(@Param("projectId") Long projectId, Pageable pageable);

	@Query("""
		    SELECT ai
		    FROM AssetItemJpaEntity ai
		    WHERE ai.project.id = :projectId
		    AND ai.enabled = :enabled
		""")
	List<AssetItemJpaEntity> findPageByProjectIdAndCondition(@Param("projectId") Long projectId,
		@Param("enabled") boolean enabled,
		Pageable pageable);

	@Query("""
		    SELECT ai
		    FROM AssetItemJpaEntity ai
		    WHERE ai.project.id = :projectId
		    AND ai.enabled = true
		""")
	List<AssetItemJpaEntity> findEnabledByProjectId(@Param("projectId") Long projectId);

	@Query("""
			SELECT COUNT(a)
			FROM AssetItemJpaEntity a
			WHERE a.project = :project
		""")
	int getCountAll(@Param("project") ProjectJpaEntity projectJpa);

	@Query("""  
			SELECT COUNT(a)
			FROM AssetItemJpaEntity a
			WHERE a.project = :project
			AND a.enabled = :enabled
		""")
	int getCountByCondition(@Param("project") ProjectJpaEntity projectJpa, @Param("enabled") boolean enabled);


	@Query("""
			SELECT a
			FROM AssetItemJpaEntity a
			WHERE a.project.id = :projectId
			AND a.id = :rowId
			AND a.enabled = true
		""")
	Optional<AssetItemJpaEntity> findEnableItemByIdAndProjectId(Long rowId, Long projectId);

	@Query("""
			SELECT a
			FROM AssetItemJpaEntity a
			WHERE a.project.id = :projectId
			AND a.id IN :rowIds
			AND a.enabled = true
		""")
	List<AssetItemJpaEntity> findEnableAllByIdsAndProjectId(List<Long> rowIds, long projectId);

	@Query("""
			SELECT a
			FROM AssetItemJpaEntity a
			WHERE a.project = :project
			AND a.id IN :rowIds
			AND a.enabled = true
		""")
	List<AssetItemJpaEntity> findEnableAllByIdsAndProject(List<Long> rowIds, ProjectJpaEntity project);

	@Query("""
			SELECT a
			FROM AssetItemJpaEntity a
			WHERE a.label IN :labels
			AND a.project = :project
			AND a.enabled = true
		""")
	List<AssetItemJpaEntity> findEnableAllByLabelsAndProject(List<String> labels, ProjectJpaEntity projectJpa);
}
