package com.locauto.backend.domain.asset.application.dto.push.command;

import java.util.Map;

import lombok.Getter;

@Getter
public class DiffCommand {
	private final Map<String, AssetItemCommand> assetItems;

	public DiffCommand( Map<String, AssetItemCommand> assetItems) {
		this.assetItems = assetItems;
	}
}
