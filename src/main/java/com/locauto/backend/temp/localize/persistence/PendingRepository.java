package com.locauto.backend.temp.localize.persistence;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.locauto.backend.domain.project.adapter.out.persistence.project.entity.ProjectJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.project.repository.ProjectJpaRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.common.enums.PendingType;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class PendingRepository {
	private final ProjectJpaRepository projectJpaRepository;
	private final PendingJpaRepository pendingJpaRepository;

	public void setPendingRequests(Project project, List<String> requestIds) {
		List<PendingJpaEntity> pendingJpaEntities = new ArrayList<>();
		ProjectJpaEntity projectJpaEntity = projectJpaRepository.findById(project.getProjectId()).get();
		for(String requestId : requestIds) {
			PendingJpaEntity entity = PendingJpaEntity.builder()
				.project(projectJpaEntity)
				.jobId(requestId)
				.type(PendingType.PENDING)
				.build();
			pendingJpaEntities.add(entity);
		}
		pendingJpaRepository.saveAll(pendingJpaEntities);
	}

	public boolean isExistingPendingRequests(Long projectId) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(projectId).get();
		return pendingJpaRepository.existsByProjectAndType(projectJpa, PendingType.PENDING);
	}

	public void completeTranslateRequest(String jobId, boolean isSuccess) {
		PendingJpaEntity pending = pendingJpaRepository.findByJobId(jobId)
			.orElseThrow(() -> new IllegalArgumentException("No pending request found for jobId: " + jobId));
		PendingType type = isSuccess ? PendingType.SUCCESS : PendingType.PARTIAL_SUCCESS;
		pending.setType(type);
		pendingJpaRepository.save(pending);
	}

	public boolean validatePendingRequest(String jobId, Project project) {
		PendingJpaEntity pending = pendingJpaRepository.findByJobId(jobId)
			.orElseThrow(() -> new IllegalArgumentException("No pending request found for jobId: " + jobId));

		return pending.getProject().getId().equals(project.getProjectId());
	}

	public boolean isAlreadyDone(Long projectId, String jobId) {
		ProjectJpaEntity projectJpa = projectJpaRepository.findById(projectId).get();
		return ! pendingJpaRepository.existsByProjectAndJobIdAndType(projectJpa, jobId,PendingType.PENDING);
	}

	public void failTranslateRequest(String jobId) {
		PendingJpaEntity pending = pendingJpaRepository.findByJobId(jobId)
			.orElseThrow(() -> new IllegalArgumentException("No pending request found for jobId: " + jobId));
		pending.setType(PendingType.FAIL);
		pendingJpaRepository.save(pending);
	}
}
