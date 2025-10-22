package com.locauto.backend.domain.asset.application.model;

import java.util.Map;

import com.locauto.backend.common.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TranslateLabelModel {
	private String label;
	private Map<Language,String> translations;
}
