package com.locauto.backend.domain.asset.application.dto.table.get;

import java.util.Map;

import com.locauto.backend.common.enums.AssetItemStatus;
import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.model.AssetWithTranslationModel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class TableListResultUnit {
	private Long id;
	private String label;
	private String route;
	private Map<Language,String> translations;
	private AssetItemStatus status;

	public static TableListResultUnit fromTranslationModel(AssetWithTranslationModel model) {
		return TableListResultUnit.builder()
			.id(model.getId())
			.label(model.getLabel()).route(model.getRoute())
			.translations(model.getTranslations())
			.status(model.isEnabled() ? AssetItemStatus.ACTIVE : AssetItemStatus.UNUSED)
			.build();
	}
}
