package com.locauto.backend.domain.asset.adapter.in.web.localize.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.in.web.localize.dto.CliLocalizeResponse;
import com.locauto.backend.domain.asset.adapter.in.web.localize.dto.TranslatedLabelResponseUnit;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeFailUnit;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeResponse;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected.SelectedLocalizeResponseUnit;
import com.locauto.backend.domain.asset.application.dto.localize.CliLocalizeResult;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.LocalizeFailResultUnit;
import com.locauto.backend.domain.asset.application.model.TranslateLabelModel;
import com.locauto.backend.domain.asset.application.model.TranslateModel;

public class CliLocalizeResponseMapper {
	public static CliLocalizeResponse fromResult(CliLocalizeResult result) {

		Map<String, TranslatedLabelResponseUnit> unitMap = new HashMap<>();
		for(TranslateLabelModel model : result.getTranslatedRows()) {
			Map<Language, String> translations = model.getTranslations();
			unitMap.put(model.getLabel(),new TranslatedLabelResponseUnit(translations));
		}
		Map<String,String> failed = new HashMap<>();
		for(LocalizeFailResultUnit failUnit : result.getFailedRows()) {
			failed.put(failUnit.getLabel() + " in " +failUnit.getFailedLanguage(), failUnit.getSourceText());
		}
		return new CliLocalizeResponse(unitMap,failed);
	}
}
