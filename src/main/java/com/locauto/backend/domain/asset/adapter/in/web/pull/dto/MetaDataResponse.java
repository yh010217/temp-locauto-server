package com.locauto.backend.domain.asset.adapter.in.web.pull.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.locauto.backend.common.enums.Language;

import lombok.Getter;

@Getter
public class MetaDataResponse {

	@JsonProperty("original_language")
	private final String originalLanguage;

	private final List<String> languages;
	// @JsonProperty("version_number")
	// private final int versionNumber;

	// public MetaDataResponse(Language originalLanguage, int versionNumber) {
	public MetaDataResponse(Language originalLanguage, List<String> languages) {
		this.originalLanguage = originalLanguage.getCode();
		this.languages = languages;
	}
}
