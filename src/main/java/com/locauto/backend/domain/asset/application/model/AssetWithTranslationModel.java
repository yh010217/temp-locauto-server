package com.locauto.backend.domain.asset.application.model;

import java.util.Map;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class AssetWithTranslationModel {

	private final Long id;
	private final String label;
	private final String route;
	private final String tag;
	private final boolean enabled;
	private final Map<Language, String> translations;
}
