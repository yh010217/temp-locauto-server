package com.locauto.backend.domain.asset.application.port.in;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.resource.ResourceAssetResult;

public interface ResourceUseCase {
	ResourceAssetResult getResourceAsset(long projectId, Language language);
}
