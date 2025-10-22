package com.locauto.backend.domain.asset.application.dto.push.mapper;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.push.command.AssetItemCommand;
import com.locauto.backend.domain.asset.application.dto.push.command.DiffCommand;
import com.locauto.backend.domain.asset.domain.AssetItem;
import com.locauto.backend.domain.asset.domain.Diff;

public class DiffMapper {
	public static Diff commandToDomain(DiffCommand diffCommand) {
		Map<String, AssetItem> assetItems = toAssetItems(diffCommand.getAssetItems());
		return new Diff(assetItems);
	}

	private static Map<String, AssetItem> toAssetItems(Map<String, AssetItemCommand> assetItemsCommand) {
		Map<String, AssetItem> assetItems = new HashMap<>();
		for (Map.Entry<String, AssetItemCommand> entry : assetItemsCommand.entrySet()) {
			assetItems.put(entry.getKey(), toAssetItem(entry.getKey(), entry.getValue()));
		}
		return assetItems;
	}

	private static AssetItem toAssetItem(String label, AssetItemCommand assetItemCommand) {
		Map<Language, String> translations = new HashMap<>();
		for (Map.Entry<String, String> commandEntry : assetItemCommand.getTranslations().entrySet()) {
			String languageStr = commandEntry.getKey();
			translations.put(Language.from(languageStr), commandEntry.getValue());
		}
		return new AssetItem(label, assetItemCommand.getRoute(), assetItemCommand.getTag(), translations);
	}
}