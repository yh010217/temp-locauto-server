package com.locauto.backend.domain.asset.application.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class AssetItemToTranslateModel {
	private Long id;
	private String label;
	private String originalText;
	private String rules;
	private String tag;
}
