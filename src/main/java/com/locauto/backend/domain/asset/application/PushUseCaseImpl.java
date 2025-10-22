package com.locauto.backend.domain.asset.application;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.locauto.backend.common.exception.InvalidAccountKeyException;
import com.locauto.backend.common.exception.ProjectNotFoundException;
import com.locauto.backend.domain.asset.application.dto.push.model.PushAggregate;
import com.locauto.backend.domain.asset.application.dto.push.command.PushCommand;
import com.locauto.backend.domain.asset.application.dto.push.result.PushResult;
import com.locauto.backend.domain.asset.application.dto.push.mapper.DiffMapper;
import com.locauto.backend.domain.asset.application.port.in.PushUseCase;
import com.locauto.backend.domain.asset.application.port.out.AssetsRepository;
import com.locauto.backend.domain.change.application.dto.VersionPair;
import com.locauto.backend.domain.change.application.port.out.VersionRepository;
import com.locauto.backend.domain.change.domain.Change;
import com.locauto.backend.domain.change.domain.ChangeTracker;
import com.locauto.backend.domain.change.domain.Version;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.asset.domain.Diff;
import com.locauto.backend.domain.asset.domain.Assets;
import com.locauto.backend.domain.user.application.AccountKeyParser;
import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.port.out.UserRepository;

@Service
@RequiredArgsConstructor
public class PushUseCaseImpl implements PushUseCase {
	private final AssetsRepository assetsRepository;
	private final VersionRepository versionRepository;

	private final ProjectRepository projectRepository;
	private final UserRepository userRepository;

	@Override
	@Transactional
	public PushResult push(PushCommand pushCommand) {
		String accountKeyValue = AccountKeyParser.parseAccountKey(pushCommand.getAccountKey());
		UserModel user = userRepository.getUserByAccountKey(accountKeyValue)
			.orElseThrow(() -> new InvalidAccountKeyException(accountKeyValue));
		Project project = projectRepository.getProjectByIdAndUser(pushCommand.getProjectId(), user)
			.orElseThrow(ProjectNotFoundException::new);
		Optional<Assets> optionalAssets = assetsRepository.getCurrentAssets(project.getProjectId());
		Diff diff = DiffMapper.commandToDomain(pushCommand.getDiff());
		PushAggregate pushAggregate = preparePush(project, optionalAssets, diff);
		assetsRepository.saveAssetsWithChange(pushAggregate);
		return PushResult.builder()
			.addedCount(pushAggregate.getChange().getAddedItems().size())
			.modifiedCount(pushAggregate.getChange().getModifiedItems().size())
			.deletedCount(pushAggregate.getChange().getDeletedItems().size())
			.build();
			// .newVersionNumber(pushAggregate.getVersion().getVersionNumber())
	}

	private PushAggregate preparePush(Project project, Optional<Assets> optionalAssets, Diff diff) {
		VersionPair versionPair = versionRepository.getLatestAndCurrentVersion(project.getProjectId());
		Version newVersion = Version.next(versionPair.getLatestVersion(), versionPair.getCurrentVersion());
		if (optionalAssets.isEmpty()) {
			// first push
			Change change = Change.fromFirstPush(diff);
			return PushAggregate.builder()
				.change(change).version(newVersion).build();
		} else {
			// nth push
			Assets currentAssets = optionalAssets.get();
			Change change = ChangeTracker.trackChange(currentAssets, diff);
			// currentAssets.apply(change); // 사실 change 기반으로 asset item 을 insert 할 거여서 크게 상관은 없음
			return PushAggregate.builder()
				.change(change).version(newVersion).build();
		}
	}
}
