package com.locauto.backend.domain.asset.adapter.in.web.localize;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locauto.backend.domain.asset.adapter.in.web.localize.dto.CliLocalizeRequest;
import com.locauto.backend.domain.asset.adapter.in.web.localize.dto.CliLocalizeResponse;
import com.locauto.backend.domain.asset.adapter.in.web.localize.mapper.CliLocalizeResponseMapper;
import com.locauto.backend.domain.asset.application.dto.localize.CliLocalizeResult;
import com.locauto.backend.domain.asset.application.port.in.TranslateUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cli/{projectId}/localize")
@RequiredArgsConstructor
public class LocalizeCliController {
	private final TranslateUseCase translateUseCase;

	@PostMapping
	@Operation(summary = "CLI 용 번역", description = "프로젝트 에셋을 번역합니다. localizeRange 는 all 또는 blank_only 중 하나를 선택할 수 있습니다.",
		security = @SecurityRequirement(name = "AccountKeyAuth"))
	public ResponseEntity<CliLocalizeResponse> localizeTable(
		@Parameter(hidden = true) @RequestHeader("Account-Key") String accountKey,
		@PathVariable Long projectId,
		@RequestBody CliLocalizeRequest request) {

		CliLocalizeResult result = translateUseCase.localizeCli(request.getLocalizeRange(), projectId, accountKey);
		return ResponseEntity.ok(CliLocalizeResponseMapper.fromResult(result));
	}
}
