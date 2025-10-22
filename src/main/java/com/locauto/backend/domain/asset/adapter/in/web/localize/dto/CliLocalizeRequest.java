package com.locauto.backend.domain.asset.adapter.in.web.localize.dto;

import com.locauto.backend.common.enums.LocalizeRange;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
public class CliLocalizeRequest {

	@Schema(allowableValues = {"all","blank_only"})
	private String localizeRange = "blank_only"; // 기본값은 "blank_only"

	public LocalizeRange getLocalizeRange() {
		return LocalizeRange.valueOf(localizeRange.toUpperCase());
	}
}
