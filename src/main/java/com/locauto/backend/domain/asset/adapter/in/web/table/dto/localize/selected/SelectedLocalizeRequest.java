package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.selected;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.locauto.backend.common.enums.Language;

import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
public class SelectedLocalizeRequest {
	private Map<String, List<Long>> selected;

	public Map<Language, List<Long>> getSelected() {
		return selected.entrySet().stream()
			.collect(Collectors.toMap(
				entry -> Language.from(entry.getKey()),
				Map.Entry::getValue
			));
	}
}
