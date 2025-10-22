package com.locauto.backend.domain.asset.application.dto.table.get;

import java.util.List;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class TableListResult {
	private int count;
	private List<TableListResultUnit> rows;
}
