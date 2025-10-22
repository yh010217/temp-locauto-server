package com.locauto.backend.domain.asset.application.dto.table.localize.selected;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class SelectedLocalizeCommand {
	Map<Language, List<Long>> selectedRows;

	public List<Language> getLanguages() {
		return selectedRows.keySet().stream().toList();
	}
	public List<Long> getRowIds() {
		Set<Long> rowIdSet = new HashSet<>();
		for (List<Long> ids : selectedRows.values()) {
			rowIdSet.addAll(ids);
		}
		return rowIdSet.stream().toList();
	}
}
