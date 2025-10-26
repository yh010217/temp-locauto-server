package com.locauto.backend.temp.localize;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.locauto.backend.temp.localize.entity.LambdaFlushRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class DevelopedLocalizeController {

	private final DevelopedLocalizeUseCase localizeUseCase;


	@PostMapping("/api/cli/{projectId}/localize/developed")
	@Operation(summary = "CLI 용 번역", description = "프로젝트 에셋을 번역합니다. localizeRange 는 all 또는 blank_only 중 하나를 선택할 수 있습니다.",
		security = @SecurityRequirement(name = "AccountKeyAuth"))
	public ResponseEntity<Map<String,String>> localizeTable(
		@Parameter(hidden = true) @RequestHeader("Account-Key") String accountKey,
		@PathVariable Long projectId,
		@RequestBody CliLocalizeRequest request) {

		boolean localizable = localizeUseCase.localize(request.getLocalizeRange(), projectId, accountKey);
		Map<String,String> responseBody = Map.of("message",
			localizable ? "Localization started. You can check the status later."
				: "Not authorized for localization");
		if(localizable) {
			return ResponseEntity.ok(responseBody);
		} else {
			return ResponseEntity.status(403).body(responseBody);
		}
	}

	@PostMapping("/api/function/{projectId}/localize/developed/flush")
	@Operation(summary = "람다용 번역 반영 API", description = "프로젝트 번역 대기열을 플러시합니다.")
	public ResponseEntity<Void> flushPendingTranslations(
		@PathVariable Long projectId,@RequestBody LambdaFlushRequest request) {

		localizeUseCase.flushPendingTranslations(projectId,request);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/api/function/{projectId}/localize/developed/error/{attemptCount}")
	@Operation(summary = "람다용 번역 오류 처리 API", description = "프로젝트 번역 대기열의 오류를 처리합니다.")
	public ResponseEntity<Void> handleTranslationError(
		@PathVariable Long projectId,@PathVariable Integer attemptCount
		,@RequestBody LambdaFlushRequest request) {

		localizeUseCase.handleTranslationError(projectId,attemptCount,request);
		return ResponseEntity.ok().build();
	}

	// @GetMapping("/api/cli/{projectId}/localize/check")
}
