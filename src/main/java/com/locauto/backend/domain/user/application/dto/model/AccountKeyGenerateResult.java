package com.locauto.backend.domain.user.application.dto.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AccountKeyGenerateResult {
	private String id;
	private String keyName;
	private String accountKey;

	public static AccountKeyGenerateResult from(AccountKeyModel accountKeyModel) {
		return new AccountKeyGenerateResult(accountKeyModel.getId(), accountKeyModel.getKeyName(), accountKeyModel.getAccountKey());
	}
}
