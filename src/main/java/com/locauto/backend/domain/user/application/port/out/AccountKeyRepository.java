package com.locauto.backend.domain.user.application.port.out;

import java.util.List;
import java.util.Optional;

import com.locauto.backend.domain.user.application.dto.model.AccountKeyModel;
import com.locauto.backend.domain.user.application.dto.model.AppUserModel;

public interface AccountKeyRepository {

	AccountKeyModel createAccountKey(String keyName,String accountKey, AppUserModel user);

	List<AccountKeyModel> getAccountKeysBySupaUid(String supaUid);

	Optional<AccountKeyModel> getAccountKeyByIdAndSupaUid(String accountKeyId, String supaUid);

	void deleteAccountKey(AccountKeyModel toDeleteAccountKey);
}
