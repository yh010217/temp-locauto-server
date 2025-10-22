package com.locauto.backend.domain.asset.application.dto.table.localize.row;

import java.util.Map;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TranslatedRowResult {
	private Long id;
	private Map<Language,String> translations;
}
