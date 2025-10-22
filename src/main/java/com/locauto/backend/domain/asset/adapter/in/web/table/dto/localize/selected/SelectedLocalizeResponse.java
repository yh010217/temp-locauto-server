package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SelectedLocalizeResponse {
	Map<Long,SelectedLocalizeResponseUnit> translated;
	List<SelectedLocalizeFailUnit> failed;
}
