package com.locauto.backend.domain.asset.adapter.in.web.localize.dto;

import java.util.Map;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TranslatedLabelResponseUnit {
	private Map<Language,String> translations;
}
