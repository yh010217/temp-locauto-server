package com.locauto.backend.domain.asset.adapter.in.web.push.dto.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

public class MetaDataRequest {
	@Schema(allowableValues = {"en", "ko", "jp"})
	@Getter
	@Setter
	@NotBlank
	@JsonProperty("original_language")
	private String originalLanguage;
	@Getter
	private Integer versionId = 0;

	@Getter
	@Setter
	private List<String> languages;

	public void setVersionId(Integer versionId) {
		this.versionId = (versionId != null) ? versionId : 0;
	}
}
