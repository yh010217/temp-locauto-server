package com.locauto.backend.domain.asset.application.port.in;

import com.locauto.backend.domain.asset.application.dto.push.command.PushCommand;
import com.locauto.backend.domain.asset.application.dto.push.result.PushResult;

public interface PushUseCase {
	PushResult push(PushCommand pushCommand);
}
