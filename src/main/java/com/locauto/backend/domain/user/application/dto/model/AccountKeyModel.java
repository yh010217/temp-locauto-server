package com.locauto.backend.domain.user.application.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class AccountKeyModel {
	private String id;
	private String keyName;
	private String accountKey;

}
