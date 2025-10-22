package com.locauto.backend.domain.asset.application.dto.resource;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResourceAssetResult {
	private Map<String,String> assets;
}
