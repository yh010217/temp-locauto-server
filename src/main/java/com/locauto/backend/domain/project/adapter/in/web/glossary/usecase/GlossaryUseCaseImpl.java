package com.locauto.backend.domain.project.adapter.in.web.glossary.usecase;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.project.adapter.in.web.glossary.repository.GlossaryRepository;
import com.locauto.backend.domain.project.application.dto.glossary.GlossaryListResult;
import com.locauto.backend.domain.project.application.dto.glossary.GlossaryListResultUnit;
import com.locauto.backend.domain.project.application.model.GlossaryGetModel;
import com.locauto.backend.domain.project.application.model.GlossarySimpleModel;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GlossaryUseCaseImpl implements GlossaryUseCase{
	private final ProjectRepository projectRepository;
	private final GlossaryRepository glossaryRepository;

	@Override
	@Transactional
	public GlossaryListResult getGlossaries(Long projectId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		List<GlossaryGetModel> glossaryGetModels = glossaryRepository.getGlossaries(project);
		List<GlossaryListResultUnit> glossaryList = glossaryGetModels.stream()
			.map(GlossaryListResultUnit::fromModel)
			.toList();
		return new GlossaryListResult(glossaryList);
	}

	@Override
	@Transactional
	public void createGlossary(String glossaryId, String targetText, Long projectId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		glossaryRepository.createGlossary(glossaryId,targetText, project);
	}
	@Override
	@Transactional
	public void updateGlossary(Map<Language,String> toUpdateText, Long projectId, String glossaryId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		// TODO : 예외 커스텀
		GlossarySimpleModel glossaryModel = glossaryRepository.getGlossaryByIdAndProject(glossaryId,project)
			.orElseThrow(() -> new IllegalArgumentException("glossary not found"));
		glossaryRepository.updateGlossary(toUpdateText, glossaryModel);
	}

	@Override
	@Transactional
	public void deleteGlossary(Long projectId, String glossaryId, String supaUid) {
		Project project = projectRepository.loadEnableProjectByIdAndUserSupaUid(projectId, supaUid)
			.orElseThrow(ProjectNotFoundException::new);
		// TODO : 예외 커스텀
		GlossarySimpleModel glossaryModel = glossaryRepository.getGlossaryByIdAndProject(glossaryId,project)
			.orElseThrow(() -> new IllegalArgumentException("glossary not found"));
		glossaryRepository.deleteGlossary(glossaryModel);
	}
}
