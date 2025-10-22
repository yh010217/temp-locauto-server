package com.locauto.backend.domain.asset.adapter.in.web.table.dto.localize.row;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RowLocalizeRequest {
	@Schema(allowableValues = {"en", "ko", "jp"})
	private List<String> languages = new ArrayList<>();
}
