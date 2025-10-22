package com.locauto.backend.domain.asset.application.dto.table.update;

import java.util.Map;

import com.locauto.backend.common.enums.AssetItemStatus;
import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class RowUpdateCommand {
	private Long rowId;
	private String label;
	private Map<Language,String> translations;
	private AssetItemStatus status;
}
