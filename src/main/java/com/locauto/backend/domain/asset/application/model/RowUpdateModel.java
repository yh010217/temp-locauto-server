package com.locauto.backend.domain.asset.application.model;

import java.util.Map;

import com.locauto.backend.common.enums.AssetItemStatus;
import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.update.RowUpdateCommand;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class RowUpdateModel {
	private Long id;
	private String label;
	private Map<Language,String> translations;
	private AssetItemStatus status;

	public static RowUpdateModel fromCommand(RowUpdateCommand command) {
		return RowUpdateModel.builder()
			.id(command.getRowId())
			.label(command.getLabel()).translations(command.getTranslations())
			.status(command.getStatus())
			.build();
	}
}
