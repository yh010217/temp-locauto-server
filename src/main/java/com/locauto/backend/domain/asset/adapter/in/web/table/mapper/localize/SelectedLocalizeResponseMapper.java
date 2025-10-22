package com.locauto.backend.domain.asset.adapter.in.web.table.mapper.localize;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeFailUnit;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeResponse;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeResponseUnit;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeResult;
import com.locauto.backend.domain.asset.application.model.TranslateModel;

public class SelectedLocalizeResponseMapper {
	public static SelectedLocalizeResponse fromResult(SelectedLocalizeResult result) {
		Map<Long, SelectedLocalizeResponseUnit> unitMap = new HashMap<>();
		for(TranslateModel model : result.getTranslatedRows()) {
			Map<Language, String> translations = model.getTranslations();
			unitMap.put(model.getId(),new SelectedLocalizeResponseUnit(translations));
		}
		List<SelectedLocalizeFailUnit> failed = result.getFailedRows().stream()
			.map(failUnit -> new SelectedLocalizeFailUnit(failUnit.getLabel(), failUnit.getSourceText()))
			.toList();
		return new SelectedLocalizeResponse(unitMap,failed);
	}
}
