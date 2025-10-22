package com.locauto.backend.domain.user.adapter.in.web.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

@Getter
public class AccountKeyListResponse {
	List<AccountKeyListUnit> accountKeys = new ArrayList<>();
	public AccountKeyListResponse(List<AccountKeyListUnit> accountKeys) {
		this.accountKeys = accountKeys;
	}
}
