package com.locauto.backend.domain.asset.application;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.InvalidAccountKeyException;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.asset.application.dto.pull.mapper.PullResultMapper;
import com.locauto.backend.domain.asset.application.dto.pull.result.PullResult;
import com.locauto.backend.domain.asset.application.port.in.PullUseCase;
import com.locauto.backend.domain.asset.application.port.out.AssetsRepository;
import com.locauto.backend.domain.asset.domain.Assets;
import com.locauto.backend.domain.project.application.port.out.ProjectLanguageRepository;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.application.AccountKeyParser;
import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.port.out.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PullUseCaseImpl implements PullUseCase {
	private final AssetsRepository assetsRepository;
	private final ProjectRepository projectRepository;
	private final ProjectLanguageRepository projectLanguageRepository;

	private final UserRepository userRepository;

	@Override
	@Transactional(readOnly = true)
	public PullResult pull(Long projectId, String accountKey) {
		String accountKeyValue = AccountKeyParser.parseAccountKey(accountKey);
		UserModel user = userRepository.getUserByAccountKey(accountKeyValue)
			.orElseThrow(() -> new InvalidAccountKeyException(accountKeyValue));
		Project project = projectRepository.getProjectByIdAndUser(projectId, user)
			.orElseThrow(ProjectNotFoundException::new);
		List<Language> languages = projectLanguageRepository.getProjectLanguagesByProject(project);
		Assets pullAssets = getPullAssets(project.getProjectId());
		return PullResultMapper.toPullResult(pullAssets, project, languages);
	}

	private Assets getPullAssets(long projectId) {
		Optional<Assets> optionalAssets = assetsRepository.getCurrentAssets(projectId);
		return optionalAssets.orElseGet(Assets::new);
	}
}
