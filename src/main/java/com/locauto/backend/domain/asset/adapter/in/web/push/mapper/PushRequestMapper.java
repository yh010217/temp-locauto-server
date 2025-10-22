package com.locauto.backend.domain.asset.adapter.in.web.push.mapper;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.common.exception.InvalidLanguageException;
import com.locauto.backend.domain.asset.adapter.in.web.push.dto.request.AssetItemRequest;
import com.locauto.backend.domain.asset.adapter.in.web.push.dto.request.PushRequest;
import com.locauto.backend.domain.asset.application.dto.push.command.AssetItemCommand;
import com.locauto.backend.domain.asset.application.dto.push.command.DiffCommand;
import com.locauto.backend.domain.asset.application.dto.push.command.PushCommand;

public class PushRequestMapper {
	public static PushCommand toPushCommand(PushRequest pushRequest, String accountKey) {
		validateLanguages(pushRequest);
		return PushCommand.builder()
			.projectId(pushRequest.getProjectId())
			.accountKey(accountKey)
			.diff(toDiffCommand(pushRequest)).build();
	}
	private static void validateLanguages(PushRequest pushRequest) {
		if (pushRequest.getMeta() != null && pushRequest.getMeta().getLanguages() != null) {
			pushRequest.getMeta().getLanguages().forEach(language -> {
				if(!Language.isPresent(language)){
					throw InvalidLanguageException.invalidCode(language);
				}
			});
		}
	}

	private static DiffCommand toDiffCommand(PushRequest pushRequest) {
		Map<String, AssetItemCommand> assetItemsCommand = toAssetItemsCommand(pushRequest.getAssetItems());
		return new DiffCommand(assetItemsCommand);
	}

	private static Map<String, AssetItemCommand> toAssetItemsCommand(Map<String, AssetItemRequest> assetItemsRequest) {
		Map<String, AssetItemCommand> assetItemsCommand = new HashMap<>();
		for (Map.Entry<String, AssetItemRequest> entry : assetItemsRequest.entrySet()) {
			assetItemsCommand.put(entry.getKey(), toAssetItemCommand(entry.getValue()));
		}
		return assetItemsCommand;
	}

	private static AssetItemCommand toAssetItemCommand(AssetItemRequest assetItemRequest) {
		return new AssetItemCommand(
			assetItemRequest.getRoute()
			, assetItemRequest.getTag()
			, assetItemRequest.getTranslations());
	}
}
