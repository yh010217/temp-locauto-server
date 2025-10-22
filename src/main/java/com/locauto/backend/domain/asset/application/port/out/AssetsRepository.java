package com.locauto.backend.domain.asset.application.port.out;

import java.util.Map;
import java.util.Optional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.push.model.PushAggregate;
import com.locauto.backend.domain.asset.domain.Assets;
import com.locauto.backend.domain.project.domain.Project;

public interface AssetsRepository {
	Optional<Assets> getCurrentAssets(Long projectId);

	void saveAssetsWithChange(PushAggregate pushAggregate);

	Map<String, String> getResourcesByProjectAndLanguage(Project project, Language language);
}
