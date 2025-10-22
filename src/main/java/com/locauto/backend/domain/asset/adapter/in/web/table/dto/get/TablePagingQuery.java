package com.locauto.backend.domain.asset.adapter.in.web.table.dto.get;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class TablePagingQuery {

	@Setter
	private int page = 1;

	@Setter
	private int size = 20;

	@Schema(allowableValues = {"Active", "Unused","All"})
	@Setter
	private String status;
	@Schema(allowableValues = {"desc", "asc"})
	@Setter
	private String direction = "desc";

	@Schema(type = "array", allowableValues = {"en", "ko", "jp"},
		description = "지원 언어 (복수 선택 시 languages=en&languages=ko 형식으로 전달)")
	@Setter
	private List<String> languages = new ArrayList<>();

}
