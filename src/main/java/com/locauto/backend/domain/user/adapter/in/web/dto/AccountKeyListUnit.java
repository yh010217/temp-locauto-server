package com.locauto.backend.domain.user.adapter.in.web.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
public class AccountKeyListUnit {
	private String id;
	private String keyName;
	private String accountKey;

	@Builder
	public AccountKeyListUnit(String id,String keyName, String accountKey) {
		this.id = id;
		this.keyName = keyName;
		this.accountKey = accountKey;
	}
}
