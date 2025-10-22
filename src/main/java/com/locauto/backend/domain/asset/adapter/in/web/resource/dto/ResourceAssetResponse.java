package com.locauto.backend.domain.asset.adapter.in.web.resource.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

import lombok.Getter;

public class ResourceAssetResponse {
	@JsonAnyGetter
	private Map<String, String> assets;

	public ResourceAssetResponse(Map<String, String> assets) {
		this.assets = assets;
	}
}
