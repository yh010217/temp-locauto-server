package com.locauto.backend.domain.project.adapter.in.web.glossary.dto;

import java.util.List;

import com.locauto.backend.domain.project.application.dto.glossary.GlossaryListResultUnit;

import lombok.AllArgsConstructor;
import lombok.Getter;
@Getter
@AllArgsConstructor
public class GlossaryListResponse {
	List<GlossaryListResponseUnit> glossaries;

	public static GlossaryListResponse from(List<GlossaryListResultUnit> glossaryResultUnits) {
		List<GlossaryListResponseUnit> responseUnits
			= glossaryResultUnits.stream().map(GlossaryListResponseUnit::fromModel).toList();
		return new GlossaryListResponse(responseUnits);
	}
}
