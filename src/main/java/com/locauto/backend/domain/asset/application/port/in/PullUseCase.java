package com.locauto.backend.domain.asset.application.port.in;

import com.locauto.backend.domain.asset.application.dto.pull.result.PullResult;

public interface PullUseCase {
	PullResult pull(Long projectId, String accountKey);
}
