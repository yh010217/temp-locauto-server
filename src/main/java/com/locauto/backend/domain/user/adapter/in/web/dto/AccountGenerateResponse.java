package com.locauto.backend.domain.user.adapter.in.web.dto;

import com.locauto.backend.domain.user.application.dto.model.AccountKeyGenerateResult;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AccountGenerateResponse {
	private String id;
	private String keyName;
	private String accountKey;

	public static AccountGenerateResponse from(AccountKeyGenerateResult accountKeyGenerateResult) {
		return new AccountGenerateResponse(accountKeyGenerateResult.getId(), accountKeyGenerateResult.getKeyName(), accountKeyGenerateResult.getAccountKey());
	}
}
