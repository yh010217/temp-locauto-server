package com.locauto.backend.domain.asset.adapter.in.web.table.dto.language_add;

import com.locauto.backend.common.enums.Language;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@NoArgsConstructor
public class ColumnAddRequest {
	@Schema(allowableValues = {"en","ko","jp"})
	private String language;

	public Language getLanguage() {
		return Language.from(language);
	}
}
