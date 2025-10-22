package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.column;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ColumnLocalizeRequest {
	private List<Long> rowIds;
}
