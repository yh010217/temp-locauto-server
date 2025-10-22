package com.locauto.backend.domain.asset.adapter.in.web.push.mapper;

import com.locauto.backend.domain.asset.adapter.in.web.push.dto.response.PushResponse;
import com.locauto.backend.domain.asset.application.dto.push.result.PushResult;

public class PushResponseMapper {
	public static PushResponse toPushResponse(PushResult pushResult){
		return PushResponse.builder()
			.addedCount(pushResult.getAddedCount())
			.modifiedCount(pushResult.getModifiedCount())
			.deletedCount(pushResult.getDeletedCount())
			.build();
			// .newVersionNumber(pushResult.getNewVersionNumber())
	}
}
