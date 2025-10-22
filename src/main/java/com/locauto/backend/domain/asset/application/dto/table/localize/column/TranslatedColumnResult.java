package com.locauto.backend.domain.asset.application.dto.table.localize.column;

import java.util.List;

import com.locauto.backend.domain.asset.application.model.TranslateModel;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TranslatedColumnResult {
	List<TranslateModel> translatedRows;
}
