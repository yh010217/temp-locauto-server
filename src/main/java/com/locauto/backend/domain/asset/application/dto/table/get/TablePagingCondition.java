package com.locauto.backend.domain.asset.application.dto.table.get;

import com.locauto.backend.common.enums.AssetItemStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class TablePagingCondition {
	private int page;
	private int size;
	private AssetItemStatus status;
	private String direction;
}
