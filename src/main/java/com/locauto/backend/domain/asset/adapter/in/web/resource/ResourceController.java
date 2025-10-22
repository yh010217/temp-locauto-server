package com.locauto.backend.domain.asset.adapter.in.web.resource;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.in.web.resource.dto.ResourceAssetResponse;
import com.locauto.backend.domain.asset.application.dto.resource.ResourceAssetResult;
import com.locauto.backend.domain.asset.application.port.in.ResourceUseCase;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resources/assets/{projectId}/{locale}")
public class ResourceController {
	private final ResourceUseCase resourceUseCase;
	@GetMapping
	@Operation(summary = "project 의 locale 에셋 추출", description = "project 의 locale 에셋을 추출한다. 보안은 아직 적용 안됨")
	public ResponseEntity<ResourceAssetResponse> getResourceAssets(
		@PathVariable Long projectId, @PathVariable String locale
	){
		Language language = Language.from(locale); // 이렇게 해도 되는진 모르겠는데.. ㅋㅋ
		ResourceAssetResult result = resourceUseCase.getResourceAsset(projectId,language);
		return ResponseEntity.ok(new ResourceAssetResponse(result.getAssets()));
	}
}
