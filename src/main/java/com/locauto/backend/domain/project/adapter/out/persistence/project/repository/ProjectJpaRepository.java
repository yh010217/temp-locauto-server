package com.locauto.backend.domain.project.adapter.out.persistence.project.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locauto.backend.common.enums.ProjectStatus;
import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.user.adapter.out.persistence.entity.UserJpaEntity;

public interface ProjectJpaRepository extends JpaRepository<ProjectJpaEntity, Long> {

	Optional<ProjectJpaEntity> findById(Long projectId);

	@Query("""
		    SELECT p
		    FROM ProjectJpaEntity p
		    WHERE p.user.supaUid = :supaUid AND p.status = :status
		""")
	List<ProjectJpaEntity> findActiveProjectByUserSupaUid(
		@Param("supaUid") UUID supaUid,
		@Param("status") ProjectStatus status);

	@Query("""
		    SELECT p
		    FROM ProjectJpaEntity p
		    WHERE p.user.supaUid = :supaUid AND p.id = :id AND p.status = :status
		""")
	Optional<ProjectJpaEntity> findByIdAndUserSupaUid(
		@Param("id") Long id,
		@Param("supaUid") UUID supaUid,
		@Param("status") ProjectStatus status);

	@Query("""
		    SELECT p
		    FROM ProjectJpaEntity p
		    WHERE p.user = :user AND p.status = :status
		""")
	List<ProjectJpaEntity> findActiveProjectByUser(
		@Param("user") UserJpaEntity user,
		@Param("status") ProjectStatus status);
	@Query("""
		    SELECT p
		    FROM ProjectJpaEntity p
		    WHERE p.id = :projectId AND p.user.id = :userId AND p.status = :status
		""")
	Optional<ProjectJpaEntity> findByIdAndUserId(Long projectId, Long userId, ProjectStatus status);
}
