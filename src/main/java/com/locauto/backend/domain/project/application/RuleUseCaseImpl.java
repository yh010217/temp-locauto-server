package com.locauto.backend.domain.project.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.project.application.port.in.RuleUseCase;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RuleUseCaseImpl implements RuleUseCase {
	private final ProjectRepository projectRepository;

	@Override
	@Transactional
	public void updateRule(String rule, Long projectId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		projectRepository.updateRules(rule, project);
	}

	@Override
	public String getRules(Long projectId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		return project.getRules();
	}
}
