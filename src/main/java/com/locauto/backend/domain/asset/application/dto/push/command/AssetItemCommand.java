package com.locauto.backend.domain.asset.application.dto.push.command;

import java.util.HashMap;
import java.util.Map;

import lombok.Getter;

public class AssetItemCommand {
	@Getter
	private final String route;
	@Getter
	private final String tag;
	@Getter
	private final Map<String, String> translations;

	public AssetItemCommand(String route, String tag, Map<String, String> translations) {
		this.route = route;
		this.tag = tag;
		this.translations = translations;
	}
}
