package com.locauto.backend.domain.user.adapter.in.web.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class AccountKeyGenerateRequest {
	private String keyName;
}
