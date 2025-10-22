package com.locauto.backend.domain.user.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locauto.backend.common.exception.InvalidAccountKeyException;
import com.locauto.backend.common.exception.UserNotFoundException;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResult;
import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResultMapper;
import com.locauto.backend.domain.project.application.port.out.ProjectRepository;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.domain.user.adapter.in.web.dto.AccountKeyListResponse;
import com.locauto.backend.domain.user.adapter.in.web.dto.AccountKeyListUnit;
import com.locauto.backend.domain.user.application.dto.model.AccountKeyGenerateResult;
import com.locauto.backend.domain.user.application.dto.model.AccountKeyModel;
import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.dto.model.AppUserModel;
import com.locauto.backend.domain.user.application.port.in.AccountKeyUseCase;
import com.locauto.backend.domain.user.application.port.out.AccountKeyRepository;
import com.locauto.backend.domain.user.application.port.out.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountKeyUseCaseImpl implements AccountKeyUseCase {
	private final UserRepository userRepository;
	private final AccountKeyRepository accountKeyRepository;
	private final ProjectRepository projectRepository;

	@Override
	@Transactional
	public AccountKeyGenerateResult generateAccountKey(String keyName, String sub) {
		AppUserModel user = userRepository.loadAppUserBySupaUid(sub).orElseThrow(() -> new UserNotFoundException(sub));
		String accountKey = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
		AccountKeyModel accountKeyModel = accountKeyRepository.createAccountKey(keyName,accountKey,user);
		return AccountKeyGenerateResult.from(accountKeyModel);
	}

	@Override
	@Transactional(readOnly = true)
	public AccountKeyListResponse getAccountKeys(String sub) {
		//TODO : response 로 바로 반환하면 곤란..
		List<AccountKeyModel> accountKeyList = accountKeyRepository.getAccountKeysBySupaUid(sub);
		//TODO : 지금은 어차피 response 로 반환하는 게 개판이어서 여기다 적었는데, 추후 mapper 로 전환
		List<AccountKeyListUnit> accountKeyListUnit = accountKeyList.stream()
			.map(akModel -> new AccountKeyListUnit(akModel.getId(), akModel.getKeyName(), "cli_"+akModel.getAccountKey()))
			.toList();
		return new AccountKeyListResponse(accountKeyListUnit);
	}

	@Override
	public void deleteAccountKey(String accountKeyId,String sub) {
		AccountKeyModel toDeleteAccountKey = accountKeyRepository.getAccountKeyByIdAndSupaUid(accountKeyId,sub)
				.orElseThrow(() -> new InvalidAccountKeyException(accountKeyId));
		accountKeyRepository.deleteAccountKey(toDeleteAccountKey);
	}

	@Override
	@Transactional(readOnly = true)
	public ProjectListResult getProjectListByAccountKey(String accountKey) {
		String accountKeyValue = AccountKeyParser.parseAccountKey(accountKey);
		UserModel userModel = userRepository.getUserByAccountKey(accountKeyValue)
			.orElseThrow(() -> new InvalidAccountKeyException(accountKeyValue));
		List<Project> projectList = projectRepository.loadProjectsListByUser(userModel);
		return ProjectListResultMapper.toProjectResult(projectList);
	}
}
