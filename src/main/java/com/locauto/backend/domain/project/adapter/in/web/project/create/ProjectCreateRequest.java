package com.locauto.backend.domain.project.adapter.in.web.project.create;

import com.locauto.backend.common.validator.laguage.ValidLanguage;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class ProjectCreateRequest {
	@NotBlank
	private String name;

	@ValidLanguage
	@Schema(allowableValues = {"ko", "en", "jp", "zh-CN", "es", "fr", "de", "pt-BR", "vi", "id", "it", "ru", "th"})
	private String baseLanguage;

	private String description;

}
