package com.locauto.backend.domain.asset.application.dto.table.get;

import java.util.List;

import com.locauto.backend.common.enums.AssetItemStatus;
import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.in.web.table.dto.get.TablePagingQuery;

import lombok.Getter;

@Getter
public class TableListCommand {
	private TablePagingCondition condition;
	private List<Language> languages;

	private TableListCommand(TablePagingCondition condition, List<Language> languages) {
		this.condition = condition;
		this.languages = languages;
	}

	public static TableListCommand fromQuery(TablePagingQuery query) {
		AssetItemStatus status
			= query.getStatus() != null ? AssetItemStatus.fromString(query.getStatus()) : AssetItemStatus.ACTIVE;
		if (!"desc".equalsIgnoreCase(query.getDirection()) && !"asc".equalsIgnoreCase(query.getDirection())
			&& query.getDirection() != null) {
			throw new IllegalArgumentException("Invalid direction value: " + query.getDirection());
		}
		String direction = query.getDirection() != null ? query.getDirection().toLowerCase() : "desc";
		if (query.getPage() <= 0) {
			throw new IllegalArgumentException("Page number cannot be negative: " + query.getPage());
		}
		TablePagingCondition condition = TablePagingCondition.builder()
			.page(query.getPage()).size(query.getSize())
			.status(status).direction(direction)
			.build();
		List<Language> languages = query.getLanguages().stream().map(Language::from).toList();

		return new TableListCommand(condition, languages);
	}
}
