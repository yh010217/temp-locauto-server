package com.locauto.backend.domain.asset.application;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.asset.application.dto.resource.ResourceAssetResult;
import com.locauto.backend.domain.asset.application.port.in.ResourceUseCase;
import com.locauto.backend.domain.asset.application.port.out.AssetsRepository;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResourceUseCaseImpl implements ResourceUseCase {
	private final ProjectRepository projectRepository;
	private final AssetsRepository assetsRepository;
	@Override
	public ResourceAssetResult getResourceAsset(long projectId, Language language) {
		Project project = projectRepository.getProjectByIdNoSecure(projectId)
			.orElseThrow(ProjectNotFoundException::new);
		// TODO : 이렇게 해도 될지는 모르겄다
		// 이 안에서, translate 되지 않은 asset 에서는 그냥 원본 텍스트를 줌.
		Map<String,String> assets
			= assetsRepository.getResourcesByProjectAndLanguage(project, language);
		return new ResourceAssetResult(assets);
	}
}
