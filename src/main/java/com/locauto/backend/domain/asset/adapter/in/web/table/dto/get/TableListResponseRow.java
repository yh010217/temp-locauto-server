package com.locauto.backend.domain.asset.adapter.in.web.table.dto.get;

import java.util.HashMap;
import java.util.Map;

import com.locauto.backend.common.enums.AssetItemStatus;
import com.locauto.backend.common.enums.Language;

import lombok.Builder;
import lombok.Getter;

public class TableListResponseRow {
	@Getter
	private Long id;
	@Getter
	private String label;
	@Getter
	private String status;
	@Getter
	private String route;
	@Getter
	private Map<String,String> translations;

	@Builder
	public TableListResponseRow(Long id, String label, AssetItemStatus status
		, Map<Language, String> translations, String route) {
		this.id = id;
		this.label = label;
		this.status = status.name().substring(0,1).toUpperCase() + status.name().substring(1).toLowerCase();
		this.route = route;
		this.translations = new HashMap<>();
		for(Map.Entry<Language,String> translationEntry : translations.entrySet()){
			this.translations.put(translationEntry.getKey().getCode(),translationEntry.getValue());
		}
	}
}
