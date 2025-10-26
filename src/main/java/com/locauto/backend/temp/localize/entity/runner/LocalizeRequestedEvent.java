package com.locauto.backend.temp.localize.entity.runner;

import java.util.List;

import com.locauto.backend.temp.localize.entity.translate.TranslateRequestWithId;

public record LocalizeRequestedEvent(
	List<TranslateRequestWithId> requestList
	, Long projectId
	// , ProjectInfoToLocalize projectInfo
) {
}
