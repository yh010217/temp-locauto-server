package com.locauto.backend.domain.asset.application.dto.push.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class PushCommand {
	private Long projectId;
	private String accountKey;
	private DiffCommand diff;
}
