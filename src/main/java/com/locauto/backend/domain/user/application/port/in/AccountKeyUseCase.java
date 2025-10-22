package com.locauto.backend.domain.user.application.port.in;

import com.locauto.backend.domain.project.application.dto.project.get.list.ProjectListResult;
import com.locauto.backend.domain.user.adapter.in.web.dto.AccountKeyListResponse;
import com.locauto.backend.domain.user.application.dto.model.AccountKeyGenerateResult;

public interface AccountKeyUseCase {
	AccountKeyGenerateResult generateAccountKey(String keyName, String sub);

	ProjectListResult getProjectListByAccountKey(String accountKey);

	AccountKeyListResponse getAccountKeys(String sub);

	void deleteAccountKey(String accountKeyId,String sub);
}
